package com.hotel.util;

public class APDUList {
    public static final byte[] AID = new byte[]{0x11, 0x22, 0x33, 0x44, 0x55, 0x00};
    public static final byte CREATE_CARD_HOTEL_INFO = (byte) 0x01;
    public static final byte GET_CARD_HOTEL_INFO = (byte) 0x02;
    public static final byte VERIFY_PIN = (byte) 0x03;
    public static final byte UPDATE_PIN = (byte) 0x04;
    public static final byte SIGN_SIGNATURE = (byte) 0x06;
    public static final byte GET_AVATAR = (byte) 0x07;
    public static final byte UPDATE_AVATAR = (byte) 0x08;
    public static final byte CREATE_PIN = (byte) 0x09;
    public static final byte GET_PUBLIC_KEY_FROM_CARD = (byte) 0x0A;
    public static final byte GET_NUMBER_RETRY = (byte) 0x11;
    public static final byte RESET_RETRY = (byte) 0x12;
    public static final byte RESET_PIN = (byte) 0x13;
}
