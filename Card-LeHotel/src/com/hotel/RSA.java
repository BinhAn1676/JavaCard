package com.hotel;
import javacard.framework.Util;
import javacard.security.KeyPair;
import javacard.security.RSAPrivateKey;
import javacard.security.RSAPublicKey;
import javacard.security.KeyBuilder;
public class RSA {
	private byte[] privateKeyCard;
	private short len_privateKeyCard;
	
	public RSA(){
		privateKeyCard = new byte[128];
	}
	public byte[] getPrivateKeyCard() { 
		return privateKeyCard; 
	}
    public void setPrivateKeyCard(byte[] privateKeyCard) { 
    	this.privateKeyCard = privateKeyCard; 
    }
	
	public short getLenPrivateKeyCard() { 
		return len_privateKeyCard; 
	}
    public void setLenPrivateKeyCard(short len_privateKeyCard) { 
    	this.len_privateKeyCard = len_privateKeyCard; 
    }
	
	public static KeyPair generateKeyPair() {
		KeyPair keyPair = new KeyPair(KeyPair.ALG_RSA, KeyBuilder.LENGTH_RSA_1024);
		keyPair.genKeyPair();
		return keyPair;
	}
	public static short serializePublicKey(RSAPublicKey key, byte[] buffer, short offset) {
		short exponentLength = key.getExponent(buffer, (short) (offset + 2));
		short modulusLength = key.getModulus(buffer, (short) (offset + 2 + exponentLength + 2));
		
		Util.setShort(buffer, offset, exponentLength);
		Util.setShort(buffer, (short) (offset + 2 + exponentLength), modulusLength);
		return (short) (4 + exponentLength + modulusLength);
	}
	public short serializePrivateKey(RSAPrivateKey key, byte[] buffer, short offset) {
        short pos = offset;
        short dLength = key.getExponent(buffer, (short) (pos + 2));
        Util.setShort(buffer, pos, dLength);
        pos += 2 + dLength;
        short modulusLength = key.getModulus(buffer, (short) (pos + 2));
        Util.setShort(buffer, pos, modulusLength);
        pos += 2 + modulusLength;
        return (short) (pos - offset);
    }
    public void deserializePrivateKey(byte[] buffer, short offset, RSAPrivateKey privateKey) {
        short pos = offset;
        short dLength = Util.getShort(buffer, pos);
        pos += 2;
        privateKey.setExponent(buffer, pos, dLength);
        pos += dLength;
        short modulusLength = Util.getShort(buffer, pos);
        pos += 2;
        privateKey.setModulus(buffer, pos, modulusLength);
        pos += modulusLength;
    }
	
}
