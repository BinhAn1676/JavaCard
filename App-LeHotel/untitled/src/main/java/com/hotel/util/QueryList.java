package com.hotel.util;

public class QueryList {
    public static final String QUERY_LOGIN = "select * from users where username = ? and password_hash = ?";
    public static final String STORE_INFO = "INSERT INTO customers (id,customer_name,customer_phone,customer_address,room_number,time_checkin,time_checkout,public_key) VALUES (?,?,?,?,?,?,?,?)";
    public static final String UPDATE_INFO = "UPDATE customers set customer_name = ?, customer_phone = ?, customer_address = ? where id = ?";
    public static final String GET_PUBLIC_KEY = "select * from customers where id = ?";
    public static final String STORE_HISTORY_PIN = "INSERT INTO pin_history (id,hash_pin)  VALUES (?,?)";
    public static final String GET_PIN_HISTORY = "select * from pin_history where id = ? and hash_pin = ?";
    public static final String STORE_PAYMENT_SERVICE = "INSERT INTO payment_service (id,customer_name,customer_phone,service_name,money) value(?,?,?,?,?)";
    public static final String GET_ALL_SERVICES = "select * from service";
    public static final String GET_ROOM_NUMBER = "SELECT room_number FROM customers WHERE id = ? AND STR_TO_DATE(time_checkout, '%d/%m/%Y %H:%i') > NOW()";
    public static final String GET_ALL_CUSTOMERS = "select * from customers";
    public static final String SEARCH_CUSTOMERS = "select * from customers where customer_name LIKE ? OR customer_address LIKE ? OR customer_phone LIKE ? OR id LIKE ?";
    public static final String GET_RECHARGE_HISTORY = "select * from recharge_history where id = ?";
    public static final String INSERT_RECHARGE_HISTORY = "INSERT INTO recharge_history (id,amount) VALUES (?,?)";
    public static final String GET_SERVICE_USAGE_HISTORY = "select * from payment_service where id = ?";
    public static final String GET_PIN_CHANGE_HISTORY = "select * from pin_history where id = ?";
    public static final String CHECK_ROOM_BUSY = "SELECT CASE WHEN EXISTS ( SELECT 1 FROM customers c WHERE c.room_number = ? AND STR_TO_DATE(?, '%d/%m/%Y %H:%i') <= STR_TO_DATE(c.time_checkout, '%d/%m/%Y %H:%i') AND STR_TO_DATE(?, '%d/%m/%Y %H:%i') >= STR_TO_DATE(c.time_checkin, '%d/%m/%Y %H:%i') ) THEN 1 ELSE 0 END AS result";
    public static final String UPDATE_TIME_CHECKOUT = "UPDATE customers SET time_checkout = ? WHERE id = ?";

    public static final String INSERT_SERVICE = "INSERT INTO service (id, name, price_per_unit,unit) VALUES (?, ?, ?, ?)";
    public static final String GET_MAX_ID_SERVICE = "select max(id) AS max_id from service";
    public static final String UPDATE_SERVICE = "UPDATE service SET name = ?, price_per_unit = ?,unit = ? WHERE id = ?";
    public static final String DELETE_SERVICE = "DELETE FROM service WHERE id = ?";

    public static final String GET_PIN_DEFAULT = "SELECT pin FROM pin_default";

    public static final String GET_MAX_ID_CUSTOMER = "select id AS max_id from sequence_id";
    public static final String UPDATE_MAX_ID_CUSTOMER = "UPDATE sequence_id SET id = ? where 1 = 1";


}
