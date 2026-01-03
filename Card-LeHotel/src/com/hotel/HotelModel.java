package com.hotel;
public class HotelModel {
	private byte[] imgAvatar, infoHotelModel;
	private short len_avatar,len_hotelModel;
	
	
	public HotelModel(){
		imgAvatar = new byte[32767];
		infoHotelModel = new byte[255];
	}
	public byte[] getImgAvatar() { 
		return imgAvatar; 
	}
    public void setImgAvatar(byte[] imgAvatar) { 
    	this.imgAvatar = imgAvatar; 
    }
    public short getLenImgAvatar() { 
    	return len_avatar; 
    }
    public void setLenImgAvatar(short len_avatar) { 
    	this.len_avatar = len_avatar; 
    }
    
    public byte[] getInfoHotelModel() { 
		return infoHotelModel; 
	}
    public void setInfoHotelModel(byte[] infoHotelModel) { 
    	this.infoHotelModel = infoHotelModel; 
    }
    public short getLenInfoHotelModel() { 
    	return len_hotelModel; 
    }
    public void setLenInfoHotelModel(short len_hotelModel) { 
    	this.len_hotelModel = len_hotelModel; 
    }
}
