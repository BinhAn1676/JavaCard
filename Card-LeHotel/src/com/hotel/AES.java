package com.hotel;

import javacard.framework.Util;
import javacard.security.AESKey;
import javacard.security.KeyBuilder;
import javacardx.crypto.Cipher;

public class AES {
    private Cipher aesCipher;
    
    public byte[] encryptAes(byte[] dataToEncrypt, AESKey aesKey) {
    	short paddingLength = (short) (16 - (dataToEncrypt.length % 16));
    	byte[] paddedData = new byte[(short) (dataToEncrypt.length + paddingLength)];
    	for (short u = 0; u < (short) dataToEncrypt.length; u++) paddedData[u] = dataToEncrypt[u];
    	for (short i = 0; i < paddingLength; i++) paddedData[(short) (dataToEncrypt.length + i)] = (byte) paddingLength;
	    aesCipher.init(aesKey, Cipher.MODE_ENCRYPT);
	    byte[] encryptedData = new byte[(short) paddedData.length];
	    aesCipher.doFinal(paddedData, (short) 0, (short) paddedData.length, encryptedData, (short) 0);
	    return encryptedData;
    }
    
    public byte[] decryptAes(byte[] dataToDecrypt, AESKey aesKey) {
	    aesCipher.init(aesKey, Cipher.MODE_DECRYPT);
	    byte[] decryptedData = new byte[(short) dataToDecrypt.length];
	    aesCipher.doFinal(dataToDecrypt, (short) 0, (short) dataToDecrypt.length, decryptedData, (short) 0);
	    short paddingLength = (short) (decryptedData[(short) (decryptedData.length - 1)] & 0xFF);
	    byte[] unpaddedData = new byte[(short) (decryptedData.length - paddingLength)];
	    for (short u = 0; u < (short) unpaddedData.length; u++) unpaddedData[u] = decryptedData[u];
	    return unpaddedData;
    }

    public AES() {
        aesCipher = Cipher.getInstance(Cipher.ALG_AES_BLOCK_128_CBC_NOPAD, false);
    }

    
}
