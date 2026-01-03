package com.hotel.dao;

import org.json.JSONObject;

import javax.naming.NamingException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DBConnection {
    private Connection conn;
    private PreparedStatement stmt;
    private ResultSet resultset;
    private ResultSetMetaData rsmd;
    public DBConnection() {
        this.conn = getConnection();
    }
    public static Connection getConnection() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/lehotel?useSSL=false&serverTimezone=UTC",
                    "root",
                    ""
            );
            System.out.println("Kết nối MySQL thành công!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return conn;
    }
    public static void closeConnection(Connection con, Statement st, ResultSet rs) throws Exception {
        if(con != null) {
            con.close();
        }
        if(st != null) {
            st.close();
        }
        if(rs != null) {
            rs.close();
        }
    }
    public int executeUpdate(String qSql, String[] params) throws SQLException {
        int executionStatus = -1;
        try {
            this.stmt = this.conn.prepareStatement(qSql);
            setParams(params);
            executionStatus = this.stmt.executeUpdate();
        } catch (SQLException e) {
            throw e;
        } finally {
            releaseResource();
        }
        return executionStatus;
    }

    public List<JSONObject> executeQuery(String qSql, String... params) throws SQLException {

        List<JSONObject> results = new ArrayList<>();
        try {
            this.stmt = this.conn.prepareStatement(qSql);
            setParams(params);
            this.resultset = this.stmt.executeQuery();
            this.rsmd = this.resultset.getMetaData();
            int rowCount = rsmd.getColumnCount();
            while (this.resultset.next()) {
                JSONObject record = new JSONObject();
                for (int i = 0; i < rowCount; i++) {
                    if (null == this.resultset.getObject(i+1)) {
                        record.put(this.rsmd.getColumnName(i+1), "");
                    } else {
                        record.put(this.rsmd.getColumnName(i+1), this.resultset.getObject(i+1).toString());
                    }
                }
                results.add(record);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw e;
        } finally {
            releaseResource();
        }
        return results;
    }
    public void releaseResource() {
        try {
            DBConnection.closeConnection(this.conn, this.stmt, this.resultset);
        } catch (Exception e) {
            try {
                if (this.conn != null) {
                    this.conn.close();
                    this.conn = null;
                }
            } catch (SQLException ex) {
                e.printStackTrace();
            }
        }
    }
    public void setParams(String[] params) throws SQLException {
        for (int i=0; i< params.length; i++) {
            stmt.setString(i+1, params[i]);
        }
    }
}
