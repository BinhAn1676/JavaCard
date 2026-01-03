package com.hotel;

import javacard.framework.*;
import javacardx.apdu.ExtendedLength;
import javacard.security.*;
import javacardx.crypto.Cipher;
import javacard.security.MessageDigest;

public class LeHotel extends Applet implements ExtendedLength {

    private static final short PIN_LEN = 6;
    private static final byte PIN_RETRY = 3;

    private byte[] pin;
    private byte[] cardHotelInfo;
    private byte[] pinTemp;
    private short cardHotelInfoLength;
    private byte tryRemaining;
    private boolean isValidated;
    private boolean isRSAKeyGenerated;


    private RSAPrivateKey rsaPriv;
    private RSAPublicKey rsaPub;
    private Signature rsaSignature;

    private RandomData random;
    private AES aesHelper;
    private final Signature signature;


	private final byte[] signatureBuffer;
	private static byte[] privateKeyBytes;


	private RSAPrivateKey privateKey;

	private RSAPublicKey publicKey;
	private AESKey aesKey;
	private MessageDigest md5;
	
	private static short MAX_SIZE = 32767;
    private static HotelModel hotelModel;
    private static short dataLen;
    private static byte[] keyData;
    
    private static PIN pinCard;
    private static RSA rsaHelper;
    private static boolean checkCreatePINFirst;
    
 
    private static final short AVATAR_MAX = 4 * 1024;
private byte[] avatarBuffer = new byte[AVATAR_MAX];
private short avatarLength = 0;

// AES key c mã hóa bi PIN
private byte[] encryptedAESKey;
private short encryptedAESKeyLength;
private AESKey pinDerivedKey; // Key derived t PIN  mã hóa AES key

    private static final byte[] PIN_DEFAULT = {
        (byte)
        '0',
        (byte)
        '0',
        (byte)
        '0',
        (byte)
        '0',
        (byte)
        '0',
        (byte)
        '0'
    };

    private LeHotel() {
        pin = new byte[PIN_LEN];
        rsaHelper = new RSA();
        hotelModel = new HotelModel();
        checkCreatePINFirst = false;
        pinCard = new PIN();
        privateKeyBytes = new byte[260];
        Util.arrayCopyNonAtomic(PIN_DEFAULT, (short) 0, pin, (short) 0, PIN_LEN);

        cardHotelInfo = new byte[256];
        pinTemp = new byte[16];
        cardHotelInfoLength = 0;
        tryRemaining = PIN_RETRY;
        isValidated = false;
        isRSAKeyGenerated = false;
        aesKey = (AESKey) KeyBuilder.buildKey(KeyBuilder.TYPE_AES, KeyBuilder.LENGTH_AES_128, false);
        pinDerivedKey = (AESKey) KeyBuilder.buildKey(KeyBuilder.TYPE_AES, KeyBuilder.LENGTH_AES_128, false);
		md5 = MessageDigest.getInstance(MessageDigest.ALG_MD5, false);
        aesHelper = new AES();
        rsaSignature = Signature.getInstance(Signature.ALG_RSA_SHA_PKCS1, false);


        random = RandomData.getInstance(RandomData.ALG_SECURE_RANDOM);
        signature = Signature.getInstance(Signature.ALG_RSA_SHA_PKCS1, false);

        signatureBuffer = JCSystem.makeTransientByteArray((short) (KeyBuilder.LENGTH_RSA_1024 / 8), JCSystem.CLEAR_ON_RESET);

		keyData = new byte[16];
		encryptedAESKey = new byte[32]; // 16 bytes AES key + padding
		encryptedAESKeyLength = 0;

    }

    public static void install(byte[] bArray, short bOffset, byte bLength) {
        new LeHotel().register(bArray, (short)(bOffset + 1), bArray[bOffset]);
    }

    public void process(APDU apdu) {
        if (selectingApplet()) return;

        byte[] buf = apdu.getBuffer();
        short len = apdu.setIncomingAndReceive();
        switch (buf[ISO7816.OFFSET_INS]) {
            case (byte) 0x01:
                createCardHotelInfo(apdu,len);
                break;
            case (byte) 0x02:
                getCardHotelInfo(apdu);
                break;
            case (byte) 0x03:
                verify(apdu,len);
                break;
            case (byte) 0x04:
                updatePINAndReencrypt(apdu,len);
                break;
            case (byte) 0x06:
                createSignature(apdu,len);
                break;
			case (byte) 0x08:
				updateAvatar(apdu,buf,len);
				break;
			case (byte) 0x07:
				getAvatar(apdu);
				break;
			case (byte) 0x09:
				createPIN(apdu,len);
				break;
			case (byte) 0x0A:
				getPublicKey(apdu);
				break;
			case (byte) 0x11:
				getTryRemaining(apdu);
				break;
			case (byte) 0x12:
				resetTryRemaining(apdu);
				break;
			case (byte) 0x13:
				resetPINAndReencrypt(apdu,len);
				break;
            default:
                ISOException.throwIt(ISO7816.SW_INS_NOT_SUPPORTED);
        }
    }

  
    
    private void verify(APDU apdu, short len) {

    byte[] buf = apdu.getBuffer();

    if (tryRemaining <= 0) {
        tryRemaining = 0;
        buf[0] = 0;
        apdu.setOutgoingAndSend((short) 0, (short) 1);
        ISOException.throwIt(ISO7816.SW_WRONG_DATA);
    }

    try {
        // Decrypt AES key t PIN trc
        byte[] pinInput = new byte[PIN_LEN];
        Util.arrayCopy(buf, ISO7816.OFFSET_CDATA, pinInput, (short) 0, len);
        //getDecryptedAESKey(pinInput);
        
        byte[] decryptedPin = aesHelper.decryptAes(pinCard.getPinCard(), aesKey);

        if (Util.arrayCompare(
                buf,
                ISO7816.OFFSET_CDATA,
                decryptedPin,
                (short) 0,
                len) == 0) {

            tryRemaining = PIN_RETRY;
            isValidated = true;
            return;
        }
    } catch (Exception e) {
        // Nu có li trong quá trình decrypt (AES key cha khi to, etc)
        // Coi nh verify tht bi
    }

    tryRemaining--;

    if (tryRemaining < 0) {
        tryRemaining = 0;
    }

    buf[0] = tryRemaining;
    apdu.setOutgoingAndSend((short) 0, (short) 1);
    ISOException.throwIt(ISO7816.SW_WRONG_DATA);
}


    
    private void getTryRemaining(APDU apdu) {
		byte[] buf = apdu.getBuffer();
		buf[0] = tryRemaining;
		apdu.setOutgoingAndSend((short) 0, (short) 1);
	}
	
	private void resetTryRemaining(APDU apdu) {
		byte[] buf = apdu.getBuffer();
		tryRemaining = PIN_RETRY;
		buf[0] = tryRemaining;
		apdu.setOutgoingAndSend((short) 0, (short) 1);
	}



    
    private void resetPINAndReencrypt(APDU apdu, short len) {
    byte[] buf = apdu.getBuffer();

    if (len != PIN_LEN) {
        ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
    }

    byte[] newPinRaw = new byte[PIN_LEN];
    Util.arrayCopy(buf, ISO7816.OFFSET_CDATA, newPinRaw, (short) 0, PIN_LEN);

    JCSystem.beginTransaction();
    try {
        byte[] encryptedNewPin = aesHelper.encryptAes(newPinRaw, aesKey);
        pinCard.setPinCard(encryptedNewPin);
        pinCard.setLenPinCard((short) encryptedNewPin.length);

        AESKey tempNewKey = (AESKey) KeyBuilder.buildKey(
                KeyBuilder.TYPE_AES,
                KeyBuilder.LENGTH_AES_128,
                false
        );
        deriveKeyFromPIN(newPinRaw, tempNewKey);

        byte[] rawAESKey = new byte[16];
        aesKey.getKey(rawAESKey, (short) 0);

        byte[] newEncryptedAESKey = aesHelper.encryptAes(rawAESKey, tempNewKey);
        Util.arrayCopy(
                newEncryptedAESKey,
                (short) 0,
                encryptedAESKey,
                (short) 0,
                (short) newEncryptedAESKey.length
        );
        encryptedAESKeyLength = (short) newEncryptedAESKey.length;
        tryRemaining = PIN_RETRY;

        JCSystem.commitTransaction();
    } catch (Exception e) {
        JCSystem.abortTransaction();
        ISOException.throwIt(ISO7816.SW_UNKNOWN);
    }
}

    
    private void updatePINAndReencrypt(APDU apdu, short len) {
        byte[] buf = apdu.getBuffer();
        
        // Kim tra có  d liu: oldPIN (6 bytes) + newPIN (6 bytes)
        if (len != (short)(PIN_LEN * 2)) {
            ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
        }
        
        // Ly oldPIN và newPIN t buffer
        byte[] oldPinRaw = new byte[PIN_LEN];
        byte[] newPinRaw = new byte[PIN_LEN];
        Util.arrayCopy(buf, ISO7816.OFFSET_CDATA, oldPinRaw, (short) 0, PIN_LEN);
        Util.arrayCopy(buf, (short)(ISO7816.OFFSET_CDATA + PIN_LEN), newPinRaw, (short) 0, PIN_LEN);
        
        // Kim tra tryRemaining
        if (tryRemaining <= 0) {
            tryRemaining = 0;
            buf[0] = 0;
            apdu.setOutgoingAndSend((short) 0, (short) 1);
            ISOException.throwIt(ISO7816.SW_WRONG_DATA);
        }
        

        byte[] decryptedPin = aesHelper.decryptAes(pinCard.getPinCard(), aesKey);
        
        if (Util.arrayCompare(oldPinRaw, (short) 0, decryptedPin, (short) 0, PIN_LEN) != 0) {
            tryRemaining--;
            if (tryRemaining < 0) {
                tryRemaining = 0;
            }
            buf[0] = tryRemaining;
            apdu.setOutgoingAndSend((short) 0, (short) 1);
            ISOException.throwIt(ISO7816.SW_WRONG_DATA);
        }
        // Verify oldPIN bng cách decrypt AES key và dùng nó decrypt encrypted PIN
        getDecryptedAESKey(oldPinRaw);
        
        // Verify thành công, bt u re-encrypt AES key
        JCSystem.beginTransaction();
        try {
            // 1. Decrypt AES key bng oldPIN-derived key (ã decrypt  trên)
            AESKey tempOldKey = (AESKey) KeyBuilder.buildKey(KeyBuilder.TYPE_AES, KeyBuilder.LENGTH_AES_128, false);
            deriveKeyFromPIN(oldPinRaw, tempOldKey);
            byte[] rawAESKey = aesHelper.decryptAes(encryptedAESKey, tempOldKey);
            
            // 2. Encrypt AES key bng newPIN-derived key
            AESKey tempNewKey = (AESKey) KeyBuilder.buildKey(KeyBuilder.TYPE_AES, KeyBuilder.LENGTH_AES_128, false);
            deriveKeyFromPIN(newPinRaw, tempNewKey);
            byte[] newEncryptedAESKey = aesHelper.encryptAes(rawAESKey, tempNewKey);
            
            // 3. Lu encrypted AES key mi
            Util.arrayCopy(newEncryptedAESKey, (short)0, encryptedAESKey, (short)0, (short)newEncryptedAESKey.length);
            encryptedAESKeyLength = (short)newEncryptedAESKey.length;
            
            // 4. Decrypt AES key  dùng cho vic mã hóa newPIN
            aesKey.setKey(rawAESKey, (short)0);
            
            // 5. Encrypt newPIN bng AES key (không thay i)
            byte[] encryptedNewPin = aesHelper.encryptAes(newPinRaw, aesKey);
            pinCard.setPinCard(encryptedNewPin);
            pinCard.setLenPinCard((short)encryptedNewPin.length);
            
            // Reset tryRemaining
            tryRemaining = PIN_RETRY;
            
            JCSystem.commitTransaction();
        } catch (Exception e) {
            JCSystem.abortTransaction();
            ISOException.throwIt(ISO7816.SW_UNKNOWN);
        }
    }
    
    // Derive key mã hóa t PIN bng MD5
    private void deriveKeyFromPIN(byte[] pin, AESKey targetKey) {
        byte[] derivedKey = new byte[16];
        md5.reset();
        md5.doFinal(pin, (short)0, PIN_LEN, derivedKey, (short)0);
        targetKey.setKey(derivedKey, (short)0);
    }
    
    // Decrypt AES key bng PIN
    private void getDecryptedAESKey(byte[] pin) {
        // Kim tra xem AES key ã c khi to cha
        if (encryptedAESKeyLength == 0) {
            ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
        }
        
        // Derive key t PIN
        deriveKeyFromPIN(pin, pinDerivedKey);
        
        // Decrypt AES key
        byte[] decryptedAESKey = aesHelper.decryptAes(encryptedAESKey, pinDerivedKey);
        
        // Set vào aesKey  dùng
        aesKey.setKey(decryptedAESKey, (short)0);
    }
    
    private void createPIN(APDU apdu, short len) {
    	byte[] buf = apdu.getBuffer();
    	byte[] rawPinCard = new byte[len];
    	Util.arrayCopy(buf,ISO7816.OFFSET_CDATA, rawPinCard, (short) 0, (short)len);
    	
    	
    	if(!checkCreatePINFirst){
    		checkCreatePINFirst = true;
    		
    		// 1. Sinh AES key ngu nhiên
    		byte[] randomAESKey = new byte[16];
    		random.generateData(randomAESKey, (short)0, (short)16);
    		
    		// 2. Derive key mã hóa t PIN
    		deriveKeyFromPIN(rawPinCard, pinDerivedKey);
    		
    		// 3. Mã hóa AES key bng PIN-derived key
    		byte[] encryptedKey = aesHelper.encryptAes(randomAESKey, pinDerivedKey);
    		Util.arrayCopy(encryptedKey, (short)0, encryptedAESKey, (short)0, (short)encryptedKey.length);
    		encryptedAESKeyLength = (short)encryptedKey.length;
    		
    		// 4. Set AES key  dùng
    		aesKey.setKey(randomAESKey, (short)0);
    	}
    	
    	// Mã hóa PIN bng AES key ( lu và verify sau)
    	byte[] encryptedPinCard = aesHelper.encryptAes(rawPinCard, aesKey);
		JCSystem.beginTransaction();
		try{
			tryRemaining = PIN_RETRY;
			pinCard.setPinCard(encryptedPinCard);
			pinCard.setLenPinCard((short)encryptedPinCard.length);
			JCSystem.commitTransaction();
		} catch (Exception e){
			JCSystem.abortTransaction();
			ISOException.throwIt(ISO7816.SW_UNKNOWN);
		}
    	
    }


    private void createCardHotelInfo(APDU apdu, short len) {
        byte[] buf = apdu.getBuffer();
        byte[] rawInformationCardHotel = new byte[len];
        short length;
        Util.arrayCopy(buf, ISO7816.OFFSET_CDATA, rawInformationCardHotel, (short) 0, (short)len);
        byte[] encryptedInformationCardHotel = aesHelper.encryptAes(rawInformationCardHotel,aesKey);
        JCSystem.beginTransaction();
        try{
			hotelModel.setInfoHotelModel(encryptedInformationCardHotel);
			hotelModel.setLenInfoHotelModel((short)encryptedInformationCardHotel.length);
			JCSystem.commitTransaction();
		} catch (Exception e){
			JCSystem.abortTransaction();
			ISOException.throwIt(ISO7816.SW_UNKNOWN);
		}
        if (!isRSAKeyGenerated) {
        	JCSystem.beginTransaction();
			KeyPair keyPair = RSA.generateKeyPair();
			privateKey = (RSAPrivateKey) keyPair.getPrivate();
			short privateKeyLen = rsaHelper.serializePrivateKey(privateKey, privateKeyBytes, (short) 0);

			byte[] encryptedPrivateKeyCard = aesHelper.encryptAes(privateKeyBytes, aesKey);
			try{
				rsaHelper.setPrivateKeyCard(encryptedPrivateKeyCard);
				rsaHelper.setLenPrivateKeyCard((short)encryptedPrivateKeyCard.length);
				JCSystem.commitTransaction();
			} catch (Exception e){
				JCSystem.abortTransaction();
				ISOException.throwIt(ISO7816.SW_UNKNOWN);
			}
			publicKey = (RSAPublicKey) keyPair.getPublic();
			isRSAKeyGenerated = true;
			
			length = RSA.serializePublicKey(publicKey, buf, (short) 0);
			apdu.setOutgoingAndSend((short) 0, length);
		} else {
			apdu.setOutgoingAndSend((short) 0, (short) 0);
		}
    }

    private void getCardHotelInfo(APDU apdu) {
        if (hotelModel.getLenInfoHotelModel() == 0) ISOException.throwIt(ISO7816.SW_RECORD_NOT_FOUND);
		
		byte[] buf = apdu.getBuffer();
		byte[] decryptedInfoHotelModel = aesHelper.decryptAes(hotelModel.getInfoHotelModel(),aesKey);
		
        apdu.setOutgoing();
        apdu.setOutgoingLength((short) decryptedInfoHotelModel.length);
		Util.arrayCopy(decryptedInfoHotelModel, (short) 0, buf, (short) 0, (short)decryptedInfoHotelModel.length);
		apdu.sendBytes((short) 0, (short)decryptedInfoHotelModel.length);
    }

	private void createSignature(APDU apdu, short len) throws ISOException {
    byte[] buf = apdu.getBuffer();
    byte[] randomCode = new byte[len];
    Util.arrayCopy(buf, ISO7816.OFFSET_CDATA, randomCode, (short) 0, len);

    if (rsaHelper.getPrivateKeyCard() == null || !isRSAKeyGenerated) {
        ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
    }
    byte[] decryptedPrivateKey = aesHelper.decryptAes(rsaHelper.getPrivateKeyCard(), aesKey);

    RSAPrivateKey rsaPrivateKey = (RSAPrivateKey) KeyBuilder.buildKey(
        KeyBuilder.TYPE_RSA_PRIVATE, KeyBuilder.LENGTH_RSA_1024, false);

    rsaHelper.deserializePrivateKey(decryptedPrivateKey, (short) 0, rsaPrivateKey);

    signature.init(rsaPrivateKey, Signature.MODE_SIGN);

    signature.sign(randomCode, (short) 0, len, signatureBuffer, (short) 0);
    apdu.setOutgoing();
    apdu.setOutgoingLength((short) signatureBuffer.length);
    apdu.sendBytesLong(signatureBuffer, (short) 0, (short) signatureBuffer.length);
}


	
	private void getPublicKey(APDU apdu) {
		if (!isRSAKeyGenerated || publicKey == null) {
			ISOException.throwIt(ISO7816.SW_CONDITIONS_NOT_SATISFIED);
		}
		byte[] buf = apdu.getBuffer();
		short length = RSA.serializePublicKey(publicKey, buf, (short) 0);
		apdu.setOutgoingAndSend((short) 0, length);
	}

	private void updateAvatar(APDU apdu, byte[] buf, short recvLen) {
		dataLen = apdu.getIncomingLength();
		if (dataLen > MAX_SIZE) ISOException.throwIt(ISO7816.SW_WRONG_LENGTH);
		short dataOffset = apdu.getOffsetCdata();
		short pointer = 0;
		byte[] rawImage = new byte[dataLen];	
		while (recvLen > 0) {
			Util.arrayCopy(buf, dataOffset, rawImage, pointer, recvLen);
			pointer += recvLen;
			recvLen = apdu.receiveBytes(dataOffset);
		}
		byte[] encryptedImgAvatar = aesHelper.encryptAes(rawImage,aesKey);
		JCSystem.beginTransaction();
		try {

			hotelModel.setImgAvatar(encryptedImgAvatar);
			hotelModel.setLenImgAvatar((short) encryptedImgAvatar.length);

			JCSystem.commitTransaction();
		} catch (Exception e) {
			JCSystem.abortTransaction();
			ISOException.throwIt(ISO7816.SW_UNKNOWN); 
		}
    
	}

private void getAvatar(APDU apdu) {
		byte[] encryptedImgAvatar = hotelModel.getImgAvatar();
        byte[] rawImgAvatar = aesHelper.decryptAes(encryptedImgAvatar,aesKey);
        short toSend = (short) rawImgAvatar.length;
        short maxLenCanSend = apdu.setOutgoing();
        apdu.setOutgoingLength(toSend);
        short sendLen;
        short pointer = 0;
        while (toSend > 0) {
	        sendLen = (toSend > maxLenCanSend) ? maxLenCanSend : toSend;
	        apdu.sendBytesLong(rawImgAvatar, pointer, sendLen);
	        toSend -= sendLen;
	        pointer += sendLen;
        }
}

	







}