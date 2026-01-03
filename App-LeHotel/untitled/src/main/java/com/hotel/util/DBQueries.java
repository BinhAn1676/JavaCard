package com.hotel.util;

import com.hotel.dao.DBConnection;
import com.hotel.model.HotelModel;
import org.json.JSONObject;

import java.sql.SQLException;
import java.util.List;

public class DBQueries {
    public boolean checkLogin(String user, String pass) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.QUERY_LOGIN;
        String[] params = {user, pass};
        try {
            List<JSONObject> list = connection.executeQuery(sql, params);
            for (JSONObject obj : list) {
                System.out.println(obj.toString());
            }
            return !list.isEmpty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void storeInformation(HotelModel hotelModel, String publicKey) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.STORE_INFO;
        String[] params = {hotelModel.getIdCard(), hotelModel.getCustomerName(),
                hotelModel.getCustomerPhone(), hotelModel.getCustomerAddress(),
                hotelModel.getHotelNumberRoom(),
                hotelModel.getHotelTimeStart(),
                hotelModel.getHotelTimeEnd(), publicKey};
        try {
            connection.executeUpdate(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateInformation(HotelModel hotelModel) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.UPDATE_INFO;
        String[] params = {hotelModel.getCustomerName(),
                hotelModel.getCustomerPhone(), hotelModel.getCustomerAddress(),
                hotelModel.getIdCard()};
        try {
            connection.executeUpdate(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public void updateTimeCheckout(HotelModel hotelModel, String timeCheckOutUpdate) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.UPDATE_TIME_CHECKOUT;
        String[] params = {timeCheckOutUpdate,
                hotelModel.getIdCard()};
        try {
            connection.executeUpdate(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void storeHisPIN(HotelModel hotelModel, String pin) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.STORE_HISTORY_PIN;
        String[] params = {hotelModel.getIdCard(), PasswordUtil.hashPassword(pin)};
        try {
            connection.executeUpdate(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void storeHisPayment(HotelModel hotelModel, String serviceName, String money) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.STORE_PAYMENT_SERVICE;
        String[] params = {hotelModel.getIdCard(), hotelModel.getCustomerName(), hotelModel.getCustomerPhone(), serviceName, money};
        try {
            connection.executeUpdate(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void storeRecharge(HotelModel hotelModel, String amount) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.INSERT_RECHARGE_HISTORY;
        String[] params = {hotelModel.getIdCard(), amount};
        try {
            connection.executeUpdate(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean checkExistPIN(HotelModel hotelModel, String pin) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.GET_PIN_HISTORY;
        String[] params = {hotelModel.getIdCard(), PasswordUtil.hashPassword(pin)};
        try {
            List<JSONObject> listResult = connection.executeQuery(sql, params);
            if (listResult.isEmpty()) {
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int getMaxIDService() throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.GET_MAX_ID_SERVICE;
        String[] params = {};
        try {
            List<JSONObject> listResult = connection.executeQuery(sql, params);
            return listResult.get(0).getInt("max_id") + 1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isRoomBusy(String roomNumber, String timeCheckin, String timeCheckout) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.CHECK_ROOM_BUSY;
        String[] params = {roomNumber, timeCheckin, timeCheckout};
        try {
            List<JSONObject> listResult = connection.executeQuery(sql, params);
            return listResult.get(0).getInt("result") == 1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int getMaxIDCustomer() throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.GET_MAX_ID_CUSTOMER;
        String[] params = {};
        try {
            List<JSONObject> listResult = connection.executeQuery(sql, params);
            for(JSONObject jsonObject : listResult) {
                System.out.println(jsonObject);
            }
            int maxId = listResult.get(0).getInt("id") + 1;
            updateMaxIdCustomer(String.valueOf(maxId));
            return maxId;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateMaxIdCustomer(String maxIdCustomer) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.UPDATE_MAX_ID_CUSTOMER;
        String[] params = {maxIdCustomer};
        try {
            connection.executeUpdate(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public String getPinDefault() throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.GET_PIN_DEFAULT;
        String[] params = {};
        try {
            List<JSONObject> listResult = connection.executeQuery(sql, params);
            return listResult.get(0).getString("pin");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<JSONObject> getAllService() throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.GET_ALL_SERVICES;
        String[] params = {};
        try {
            List<JSONObject> listResult = connection.executeQuery(sql, params);
            for (JSONObject obj : listResult) {
                System.out.println(obj.toString());
            }
            return listResult;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public String getPublicKey(HotelModel hotelModel) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.GET_PUBLIC_KEY;
        String[] params = {hotelModel.getIdCard()};
        try {
            List<JSONObject> list = connection.executeQuery(sql, params);
            if (list.isEmpty()) {
                return null;
            } else {
                JSONObject obj = list.get(0);
                System.out.println(obj.toString());
                return obj.getString("public_key");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public String getRoomNumber(HotelModel hotelModel) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.GET_ROOM_NUMBER;
        String[] params = {hotelModel.getIdCard()};
        try {
            List<JSONObject> list = connection.executeQuery(sql, params);
            if (list.isEmpty()) {
                return null;
            } else {
                JSONObject obj = list.get(0);
                System.out.println(obj.toString());
                return obj.getString("room_number");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<JSONObject> getAllCustomers() throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.GET_ALL_CUSTOMERS;
        String[] params = {};
        try {
            return connection.executeQuery(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<JSONObject> searchCustomers(String searchTerm) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.SEARCH_CUSTOMERS;
        String searchPattern = "%" + searchTerm + "%";
        String[] params = {searchPattern, searchPattern, searchPattern,searchPattern};
        try {
            return connection.executeQuery(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<JSONObject> getRechargeHistory(String customerId) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.GET_RECHARGE_HISTORY;
        String[] params = {customerId};
        try {
            return connection.executeQuery(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<JSONObject> getServiceUsageHistory(String customerId) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.GET_SERVICE_USAGE_HISTORY;
        String[] params = {customerId};
        try {
            return connection.executeQuery(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<JSONObject> getPinChangeHistory(String customerId) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.GET_PIN_CHANGE_HISTORY;
        String[] params = {customerId};
        try {
            return connection.executeQuery(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void insertService(String serviceName, double price, String unit) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.INSERT_SERVICE;
        String[] params = {String.valueOf(getMaxIDService()), serviceName, String.valueOf(price), unit};
        try {
            connection.executeUpdate(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateService(int serviceId, String serviceName, double price, String unit) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.UPDATE_SERVICE;
        String[] params = {serviceName, String.valueOf(price), unit, String.valueOf(serviceId)};
        try {
            connection.executeUpdate(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteService(int serviceId) throws SQLException {
        DBConnection connection = new DBConnection();
        String sql = QueryList.DELETE_SERVICE;
        String[] params = {String.valueOf(serviceId)};
        try {
            connection.executeUpdate(sql, params);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
