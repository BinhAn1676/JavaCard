package com.hotel.model;

public class HotelModel {
    private String idCard;
    private String customerName;
    private String customerPhone;
    private String customerAddress;
    private String customerMoney;
    private String hotelNumberRoom;
    private String hotelTimeStart;
    private String hotelTimeEnd;
    private String customerAvatar;

    public HotelModel() {
    }

    public HotelModel(String idCard, String customerName, String customerPhone, String customerAddress, String customerMoney, String hotelNumberRoom, String hotelTimeStart, String hotelTimeEnd) {
        this.idCard = idCard;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.customerAddress = customerAddress;
        this.customerMoney = customerMoney;
        this.hotelNumberRoom = hotelNumberRoom;
        this.hotelTimeStart = hotelTimeStart;
        this.hotelTimeEnd = hotelTimeEnd;
    }

    public String getCustomerAvatar() {
        return customerAvatar;
    }

    public void setCustomerAvatar(String customerAvatar) {
        this.customerAvatar = customerAvatar;
    }

    public String getIdCard() {
        return idCard;
    }

    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerAddress() {
        return customerAddress;
    }

    public void setCustomerAddress(String customerAddress) {
        this.customerAddress = customerAddress;
    }

    public String getCustomerMoney() {
        return customerMoney;
    }

    public void setCustomerMoney(String customerMoney) {
        this.customerMoney = customerMoney;
    }

    public String getHotelNumberRoom() {
        return hotelNumberRoom;
    }

    public void setHotelNumberRoom(String hotelNumberRoom) {
        this.hotelNumberRoom = hotelNumberRoom;
    }

    public String getHotelTimeStart() {
        return hotelTimeStart;
    }

    public void setHotelTimeStart(String hotelTimeStart) {
        this.hotelTimeStart = hotelTimeStart;
    }

    public String getHotelTimeEnd() {
        return hotelTimeEnd;
    }

    public void setHotelTimeEnd(String hotelTimeEnd) {
        this.hotelTimeEnd = hotelTimeEnd;
    }



    @Override
    public String toString() {
        return "HotelModel{" +
                "idCard='" + idCard + '\'' +
                ", customerName='" + customerName + '\'' +
                ", customerPhone='" + customerPhone + '\'' +
                ", customerAddress='" + customerAddress + '\'' +
                ", customerMoney='" + customerMoney + '\'' +
                ", hotelNumberRoom='" + hotelNumberRoom + '\'' +
                ", hotelTimeStart='" + hotelTimeStart + '\'' +
                ", hotelTimeEnd='" + hotelTimeEnd + '\'' +
                ", customerAvatar='" + customerAvatar + '\'' +
                '}';
    }
}
