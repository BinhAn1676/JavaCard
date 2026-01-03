package com.hotel;
public class PIN {
	private byte[] pinCard;
	private short len_pinCard;
	
	public PIN(){
		pinCard = new byte[16];
	}
	public byte[] getPinCard() { 
		return pinCard; 
	}
    public void setPinCard(byte[] pinCard) { 
    	this.pinCard = pinCard; 
    }
	
	public short getLenPinCard() { 
		return len_pinCard; 
	}
    public void setLenPinCard(short len_pinCard) { 
    	this.len_pinCard = len_pinCard; 
    }
	
}
