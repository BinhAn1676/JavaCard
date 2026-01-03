package com.hotel.process;

import com.hotel.model.HotelModel;
import com.hotel.util.DBQueries;

import javax.smartcardio.*;
import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Random;

import static com.hotel.util.APDUList.*;
import static java.lang.Character.digit;

public class Manager {
    private static Manager instance = null;
    private Card card;
    private boolean statusConnect = false;

    public void connect() throws CardException {
        if (!statusConnect) {
            TerminalFactory factory = TerminalFactory.getDefault();
            List<CardTerminal> terminals = factory.terminals().list();
            Card card = terminals.get(0).connect("*");
            CardChannel channel = card.getBasicChannel();
            CommandAPDU selectCommand = new CommandAPDU(0x00, 0xA4, 0x04, 0x00, AID);
            ResponseAPDU response = channel.transmit(selectCommand);
            if (response.getSW1() == 0x90 && response.getSW2() == 0x00) {
                this.card = card;
                statusConnect = true;
                return;
            }
            throw new CardException("Incorrect AID");
        }

    }


    public boolean getStatusConnect() {
        System.out.println(statusConnect);
        return statusConnect;
    }

    public void disconnect() throws CardException {
        this.card = null;
        statusConnect = false;
    }

    public ResponseAPDU transmit(CommandAPDU command) throws NullPointerException, CardException {
        return card.getBasicChannel().transmit(command);
    }
    public Integer createPIN(String newPIN) throws CardException {
        byte[] data = (newPIN).getBytes();
        CommandAPDU updateCommand = new CommandAPDU(0x00, CREATE_PIN, 0x00, 0x00, data);
        ResponseAPDU response = transmit(updateCommand);
        return response.getSW1() == 0x90 && response.getSW2() == 0x00 ? null : (int) response.getData()[0];
    }
    public Integer resetPIN(String newPIN) throws CardException {
        byte[] data = (newPIN).getBytes();
        CommandAPDU updateCommand = new CommandAPDU(0x00, RESET_PIN, 0x00, 0x00, data);
        ResponseAPDU response = transmit(updateCommand);
        return response.getSW1() == 0x90 && response.getSW2() == 0x00 ? null : (int) response.getData()[0];
    }

    public String createIdCard() {
        DBQueries dbQueries = new DBQueries();
        String idCard = "";
        try {
            idCard = "KH" + String.valueOf(dbQueries.getMaxIDCustomer());
            return idCard;
        } catch (SQLException e) {
            System.out.println("Kiểm tra lại bảng/database");
            Random r = new Random();
            int a = 100000000;
            int b = 999999990;
            int id = r.nextInt((b - a) + 1) + a;
            return String.valueOf(id);
        }

    }



    public Integer updatePin(String currentPIN, String newPIN) throws CardException {
        // Gửi cả oldPIN và newPIN đến card để card tự verify và re-encrypt
        byte[] oldPinBytes = currentPIN.getBytes();
        byte[] newPinBytes = newPIN.getBytes();
        
        // Ghép oldPIN + newPIN thành một mảng byte
        byte[] combinedData = new byte[oldPinBytes.length + newPinBytes.length];
        System.arraycopy(oldPinBytes, 0, combinedData, 0, oldPinBytes.length);
        System.arraycopy(newPinBytes, 0, combinedData, oldPinBytes.length, newPinBytes.length);
        
        CommandAPDU updateCommand = new CommandAPDU(0x00, UPDATE_PIN, 0x00, 0x00, combinedData);
        ResponseAPDU response = transmit(updateCommand);
        
        // Nếu thành công (SW=9000), return null
        if (response.getSW1() == 0x90 && response.getSW2() == 0x00) {
            return null;
        }
        
        // Nếu thất bại, kiểm tra data
        byte[] data = response.getData();
        if (data == null || data.length == 0) {
            System.out.println("UpdatePin failed: No data in response. SW=" + 
                Integer.toHexString(response.getSW()));
            return 0;
        }
        
        return (int) data[0];
    }

    public Integer verify(String pin) throws CardException {
        CommandAPDU verify = new CommandAPDU(0x00, VERIFY_PIN, 0x00, 0x00, pin.getBytes());
        ResponseAPDU responseAPDU = transmit(verify);
        if (responseAPDU.getSW1() == 0x90 && responseAPDU.getSW2() == 0x00) {
            return null;
        }
        
        // Kiểm tra xem có data không
        byte[] data = responseAPDU.getData();
        if (data == null || data.length == 0) {
            // Không có data, có thể do lỗi khác (chưa tạo PIN, etc)
            System.out.println("Verify failed: No data in response. SW=" + 
                Integer.toHexString(responseAPDU.getSW()));
            return 0; // Trả về 0 để báo lỗi
        }
        
        System.out.println("Try remaining: " + (int) data[0]);
        return (int) data[0];
    }

    public boolean statusCardIsLock() throws CardException {
        CommandAPDU verify = new CommandAPDU(0x00, GET_NUMBER_RETRY, 0x00, 0x00);
        ResponseAPDU responseAPDU = transmit(verify);
        if (responseAPDU.getSW1() == 0x90 && responseAPDU.getSW2() == 0x00) {
            System.out.println("Test check lock: "+ (int) responseAPDU.getData()[0]);
             return (int) responseAPDU.getData()[0] < 1;
        }
        return false;
    }
    public void unlockCard() throws CardException {
        CommandAPDU verify = new CommandAPDU(0x00, RESET_RETRY, 0x00, 0x00);
        ResponseAPDU responseAPDU = transmit(verify);
        if (responseAPDU.getSW1() == 0x90 && responseAPDU.getSW2() == 0x00) {
            Integer test = (int) responseAPDU.getData()[0];
            System.out.println("Check unlockCard: "+test.toString());
        }
    }

    public HotelModel createCardHotelInfo(HotelModel hotelModel) throws CardException {
        CommandAPDU createCommand = new CommandAPDU(0x00, CREATE_CARD_HOTEL_INFO, 0x00, 0x00, objectToByte(hotelModel));
        ResponseAPDU createResponse = transmit(createCommand);
        if (createResponse.getSW1() != 0x90 || createResponse.getSW2() != 0x00) {
            return null;
        }
        // Chỉ lưu public key nếu có trả về
        if (createResponse.getData() != null && createResponse.getData().length > 0) {
            generateKey(hotelModel, createResponse.getData());
        }
        return hotelModel;
    }

    private void generateKey(HotelModel hotelModel, byte[] data) {
        int offset = 0x00;
        int exponentLength = makeInteger(data, offset);
        int modulusLength = makeInteger(data, offset + 2 + exponentLength);
        byte[] exponentBytes = copyOfRange(data, offset + 2, exponentLength);
        byte[] modulusBytes = copyOfRange(data, offset + 2 + exponentLength + 2, modulusLength);
        
        System.out.println("=== GENERATE KEY FROM CARD ===");
        System.out.println("Exponent length: " + exponentLength);
        System.out.println("Modulus length: " + modulusLength);
        System.out.println("Exponent hex: " + toHexString(exponentBytes));
        System.out.println("Modulus hex (first 40 chars): " + toHexString(modulusBytes).substring(0, Math.min(40, modulusBytes.length * 2)));
        
        PublicKey publicKey = generatePublicKey(exponentBytes, modulusBytes);

        if (publicKey == null) {
            System.out.println("ERROR: Failed to generate public key!");
            return;
        }
        
        System.out.println("Public key generated successfully");
        System.out.println("Saving to DB...");
        
        DBQueries dbQueries = new DBQueries();
        try {
            //Lưu thông tin khách hàng + public key
            dbQueries.storeInformation(hotelModel, toHexString(publicKey.getEncoded()));
            System.out.println("=== END GENERATE KEY ===");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    public static PublicKey generatePublicKey(byte[] exponentBytes, byte[] modulusBytes) {
        BigInteger exponent = new BigInteger(1, exponentBytes);
        BigInteger modulus = new BigInteger(1, modulusBytes);

        try {
            RSAPublicKeySpec publicKeySpec = new RSAPublicKeySpec(modulus, exponent);
            KeyFactory factory = KeyFactory.getInstance("RSA");

            return factory.generatePublic(publicKeySpec);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            return null;
        }
    }

    public static PublicKey generatePublicKey(byte[] data) {
        try {
            X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(data);
            KeyFactory factory = KeyFactory.getInstance("RSA");

            return factory.generatePublic(x509EncodedKeySpec);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            return null;
        }
    }

    public static String toHexString(byte[] bytes) {
        StringBuilder stringBuilder = new StringBuilder();
        String data;

        for (byte _byte : bytes) {
            data = String.format("%02X", _byte);
            stringBuilder.append(data);
        }
        return stringBuilder.toString();
    }

    public static byte[] fromHexString(String data) {
        int length = data.length();
        byte[] result = new byte[length / 2];

        for (int i = 0; i < length; i += 2) {
            result[i / 2] = (byte) ((digit(data.charAt(i), 16) << 4) + digit(data.charAt(i + 1), 16));
        }
        return result;
    }

    public static byte[] copyOfRange(byte[] original, int offset, int length) {
        if (length < 0) {
            throw new IllegalArgumentException("length is negative");
        }

        byte[] result = new byte[length];

        System.arraycopy(original, offset, result, 0, Math.min(original.length - offset, length));
        return result;
    }

    public static int makeInteger(byte[] bytes, int offset) {
        return ((int) bytes[offset] << 8) + ((int) bytes[offset + 1] & 255);
    }


    public boolean verifyRSA(HotelModel hotelModel) throws CardException, RuntimeException, SQLException {
        Random random = new Random();
        String code = String.valueOf(random.nextInt(900000) + 100000);
        System.out.println("=== RSA VERIFICATION ===");
        System.out.println("Challenge code: " + code);
        System.out.println("Challenge bytes (hex): " + toHexString(code.getBytes(StandardCharsets.UTF_8)));

        byte[] signature = getSignature(code);
        System.out.println("Signature: " + (signature == null ? "NULL" : "Length=" + signature.length));
        if (signature != null) {
            System.out.println("Signature (hex, first 40 chars): " + toHexString(signature).substring(0, Math.min(40, signature.length * 2)));
        }

        if (signature == null) {
            System.out.println("ERROR: Signature is null!");
            return false;
        }

        // Lấy public key từ DB
        PublicKey keyFromDB = null;
        try {
            keyFromDB = getPublicKey(hotelModel);
            System.out.println("\n=== PUBLIC KEY FROM DB ===");
            System.out.println("Public Key: " + (keyFromDB == null ? "NULL" : keyFromDB.getAlgorithm()));
            if (keyFromDB != null) {
                java.security.interfaces.RSAPublicKey rsaKey = (java.security.interfaces.RSAPublicKey) keyFromDB;
                System.out.println("Public exponent: " + rsaKey.getPublicExponent());
                System.out.println("Modulus (first 40 chars): " + rsaKey.getModulus().toString(16).substring(0, 40));
            }
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            e.printStackTrace();
            return false;
        }

        if (keyFromDB == null) {
            System.out.println("ERROR: Public key from DB is null");
            return false;
        }

        // Lấy public key trực tiếp từ card để so sánh
        System.out.println("\n=== COMPARING WITH CARD KEY ===");
//        try {
//            PublicKey keyFromCard = getPublicKeyFromCard();
//            if (keyFromCard != null) {
//                java.security.interfaces.RSAPublicKey rsaKeyCard = (java.security.interfaces.RSAPublicKey) keyFromCard;
//                java.security.interfaces.RSAPublicKey rsaKeyDB = (java.security.interfaces.RSAPublicKey) keyFromDB;
//
//                boolean modulusMatch = rsaKeyCard.getModulus().equals(rsaKeyDB.getModulus());
//                boolean exponentMatch = rsaKeyCard.getPublicExponent().equals(rsaKeyDB.getPublicExponent());
//
//                System.out.println("Modulus match: " + modulusMatch);
//                System.out.println("Exponent match: " + exponentMatch);
//
//                if (!modulusMatch || !exponentMatch) {
//                    System.out.println("ERROR: Public key from card does NOT match public key in DB!");
//                    System.out.println("This means the card regenerated a new RSA key pair.");
//                }
//            }
//        } catch (Exception e) {
//            System.out.println("Could not get public key from card for comparison: " + e.getMessage());
//        }

        boolean result = accuracy(signature, keyFromDB, code);
        System.out.println("\nVerification result: " + result);
        System.out.println("=== END VERIFICATION ===");
        return result;
    }

    private byte[] getSignature(String code) throws CardException {
        CommandAPDU getCommand = new CommandAPDU(0x00, SIGN_SIGNATURE, 0x00, 0x00,
                code.getBytes(StandardCharsets.UTF_8));
        ResponseAPDU response = transmit(getCommand);
        return response.getSW1() == 0x90 && response.getSW2() == 0x00 ? response.getData() : null;
    }


    public static boolean accuracy(byte[] signature, PublicKey publicKey, String code) {
        try {
            Signature verifier = Signature.getInstance("SHA1withRSA");
            verifier.initVerify(publicKey);
            verifier.update(code.getBytes(StandardCharsets.UTF_8));
            return verifier.verify(signature);
        } catch (NoSuchAlgorithmException | SignatureException | InvalidKeyException e) {
            e.printStackTrace();
            return false;
        }
    }

    public PublicKey getPublicKey(HotelModel hotelModel) throws CardException, NoSuchAlgorithmException, InvalidKeySpecException {
        DBQueries dbQueries = new DBQueries();
        try {
            String publicKey = dbQueries.getPublicKey(hotelModel);
            return generatePublicKey(fromHexString(publicKey));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public HotelModel updateCardHotelInfo(HotelModel hotelModel) throws CardException {
        CommandAPDU createCommand = new CommandAPDU(0x00, CREATE_CARD_HOTEL_INFO, 0x00, 0x00, objectToByte(hotelModel));
        ResponseAPDU createResponse = transmit(createCommand);
        if (createResponse.getSW1() != 0x90 || createResponse.getSW2() != 0x00) {
            return null;
        }
        return hotelModel;
    }

    public HotelModel getCardHotelInfo() {
        try {
            CommandAPDU getCommand = new CommandAPDU(0x00, GET_CARD_HOTEL_INFO, 0x00, 0x00);
            ResponseAPDU response = transmit(getCommand);

            if (response.getSW1() != 0x90 || response.getSW2() != 0x00) {
                return null;
            }
            return parseData(response.getData());
        } catch (CardException | ParseException e) {
            return null;
        }
    }

    public byte[] objectToByte(HotelModel hotelModel) {
        byte[] idCardBytes = hotelModel.getIdCard().getBytes(StandardCharsets.UTF_8);
        byte[] nameBytes = hotelModel.getCustomerName().getBytes(StandardCharsets.UTF_8);
        byte[] phoneBytes = hotelModel.getCustomerPhone().getBytes(StandardCharsets.UTF_8);
        byte[] addressBytes = hotelModel.getCustomerAddress().getBytes(StandardCharsets.UTF_8);
        byte[] moneyBytes = hotelModel.getCustomerMoney().getBytes(StandardCharsets.UTF_8);
        byte[] roomBytes = hotelModel.getHotelNumberRoom().getBytes(StandardCharsets.UTF_8);
        byte[] timeStartBytes = hotelModel.getHotelTimeStart().getBytes(StandardCharsets.UTF_8);
        byte[] timeEndBytes = hotelModel.getHotelTimeEnd().getBytes(StandardCharsets.UTF_8);
        String avatarPath = hotelModel.getCustomerAvatar() != null ? hotelModel.getCustomerAvatar() : "";
        byte[] avatarBytes = avatarPath.getBytes(StandardCharsets.UTF_8);

        int totalLength = 9 + idCardBytes.length + nameBytes.length + phoneBytes.length + addressBytes.length
                + moneyBytes.length + roomBytes.length + timeStartBytes.length + timeEndBytes.length + avatarBytes.length;

        byte[] result = new byte[totalLength];
        short offset = 0;
        result[offset++] = (byte) idCardBytes.length;
        System.arraycopy(idCardBytes, 0, result, offset, idCardBytes.length);
        offset += idCardBytes.length;

        result[offset++] = (byte) nameBytes.length;
        System.arraycopy(nameBytes, 0, result, offset, nameBytes.length);
        offset += nameBytes.length;

        result[offset++] = (byte) phoneBytes.length;
        System.arraycopy(phoneBytes, 0, result, offset, phoneBytes.length);
        offset += phoneBytes.length;

        result[offset++] = (byte) addressBytes.length;
        System.arraycopy(addressBytes, 0, result, offset, addressBytes.length);
        offset += addressBytes.length;

        result[offset++] = (byte) moneyBytes.length;
        System.arraycopy(moneyBytes, 0, result, offset, moneyBytes.length);
        offset += moneyBytes.length;

        result[offset++] = (byte) roomBytes.length;
        System.arraycopy(roomBytes, 0, result, offset, roomBytes.length);
        offset += roomBytes.length;

        result[offset++] = (byte) timeStartBytes.length;
        System.arraycopy(timeStartBytes, 0, result, offset, timeStartBytes.length);
        offset += timeStartBytes.length;

        result[offset++] = (byte) timeEndBytes.length;
        System.arraycopy(timeEndBytes, 0, result, offset, timeEndBytes.length);
        offset += timeEndBytes.length;

        result[offset++] = (byte) avatarBytes.length;
        System.arraycopy(avatarBytes, 0, result, offset, avatarBytes.length);

        return result;
    }

    public boolean updateAvatar(byte[] avatar) throws CardException {
        CommandAPDU updateCommand = new CommandAPDU(0x00, UPDATE_AVATAR, 0x00, 0x00, avatar);
        ResponseAPDU response = transmit(updateCommand);
        return response.getSW1() == 0x90 && response.getSW2() == 0x00;
    }

    public byte[] getAvatar() throws CardException {
        CommandAPDU getCommand = new CommandAPDU(0x00, GET_AVATAR, 0x00, 0x00);
        ResponseAPDU response = transmit(getCommand);
        return response.getSW1() == 0x90 && response.getSW2() == 0x00 ? response.getData() : null;
    }


    private HotelModel parseData(byte[] bytesArray) throws ParseException {
        if (bytesArray == null || bytesArray.length < 1) {
            return null;
        }

        HotelModel hotelModel = new HotelModel();
        int offset = 0;
        java.util.function.Function<Integer, String> readField = (startOffset) -> {
            int len = bytesArray[startOffset] & 0xFF;
            byte[] data = Arrays.copyOfRange(bytesArray, startOffset + 1, startOffset + 1 + len);
            return new String(data, StandardCharsets.UTF_8);
        };

        String idCard = readField.apply(offset);
        offset += 1 + idCard.getBytes(StandardCharsets.UTF_8).length;

        String customerName = readField.apply(offset);
        offset += 1 + customerName.getBytes(StandardCharsets.UTF_8).length;

        String customerPhone = readField.apply(offset);
        offset += 1 + customerPhone.getBytes(StandardCharsets.UTF_8).length;

        String customerAddress = readField.apply(offset);
        offset += 1 + customerAddress.getBytes(StandardCharsets.UTF_8).length;

        String customerMoney = readField.apply(offset);
        offset += 1 + customerMoney.getBytes(StandardCharsets.UTF_8).length;

        String hotelNumberRoom = readField.apply(offset);
        offset += 1 + hotelNumberRoom.getBytes(StandardCharsets.UTF_8).length;

        String hotelTimeStart = readField.apply(offset);
        offset += 1 + hotelTimeStart.getBytes(StandardCharsets.UTF_8).length;

        String hotelTimeEnd = readField.apply(offset);
        offset += 1 + hotelTimeEnd.getBytes(StandardCharsets.UTF_8).length;

        String customerAvatar = "";
        if (offset < bytesArray.length) {
            try {
                customerAvatar = readField.apply(offset);
            } catch (Exception e) {
                customerAvatar = "";
            }
        }

        hotelModel.setIdCard(idCard);
        hotelModel.setCustomerName(customerName);
        hotelModel.setCustomerPhone(customerPhone);
        hotelModel.setCustomerAddress(customerAddress);
        hotelModel.setCustomerMoney(customerMoney);
        hotelModel.setHotelNumberRoom(hotelNumberRoom);
        hotelModel.setHotelTimeStart(hotelTimeStart);
        hotelModel.setHotelTimeEnd(hotelTimeEnd);
        hotelModel.setCustomerAvatar(customerAvatar);

        return hotelModel;
    }

    public PublicKey getPublicKeyFromCard() throws CardException {
        CommandAPDU getCommand = new CommandAPDU(0x00, GET_PUBLIC_KEY_FROM_CARD, 0x00, 0x00);
        ResponseAPDU response = transmit(getCommand);
        if (response.getSW1() != 0x90 || response.getSW2() != 0x00) {
            System.out.println("ERROR: Cannot get public key from card. SW=" + 
                Integer.toHexString(response.getSW()));
            return null;
        }
        
        byte[] data = response.getData();
        int offset = 0x00;
        int exponentLength = makeInteger(data, offset);
        int modulusLength = makeInteger(data, offset + 2 + exponentLength);
        byte[] exponentBytes = copyOfRange(data, offset + 2, exponentLength);
        byte[] modulusBytes = copyOfRange(data, offset + 2 + exponentLength + 2, modulusLength);
        
        System.out.println("=== PUBLIC KEY FROM CARD ===");
        System.out.println("Exponent length: " + exponentLength);
        System.out.println("Modulus length: " + modulusLength);
        System.out.println("Exponent hex: " + toHexString(exponentBytes));
        System.out.println("Modulus hex (first 40): " + toHexString(modulusBytes).substring(0, Math.min(40, modulusBytes.length * 2)));
        
        return generatePublicKey(exponentBytes, modulusBytes);
    }

    public static Manager getInstance() {
        return instance == null ? instance = new Manager() : instance;
    }
}
