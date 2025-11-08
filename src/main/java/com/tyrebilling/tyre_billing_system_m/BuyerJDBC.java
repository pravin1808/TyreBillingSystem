package com.tyrebilling.tyre_billing_system_m;

import javafx.collections.FXCollections;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class BuyerJDBC {
    static final String url ="jdbc:postgresql://localhost:5432/tyre_shop";
    static final String user = "postgres";
    static final String password = "Akhil";

    static Connection conn;

    public static boolean buyerExists(long mobileNumber) {
        String sql = "SELECT COUNT(*) FROM buyers WHERE mobileNumber = ?";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, mobileNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0; // true if exists
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false; // default if not found or error
    }

    public static boolean buyerExistsForUpdate(long mobileNumber,String buyerName) {
        String sql = "SELECT COUNT(*) FROM buyers WHERE mobileNumber = ? AND buyerName != ?";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, mobileNumber);
            ps.setString(2,buyerName);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0; // true if exists
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false; // default if not found or error
    }



    public static void NewBuyer(String buyerName,long mobileNumber,String address,String gstUin,String stateName,int code) throws SQLException {
        try {
            conn = DriverManager.getConnection(url, user, password);
        }catch (SQLException e){
            e.printStackTrace();
        }

        String sql = "INSERT INTO buyers (buyerName, mobileNumber, address, gstUin, stateName, code) VALUES (?,?,?,?,?,?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1,buyerName);
        ps.setLong(2,mobileNumber);
        ps.setString(3,address);
        ps.setString(4,gstUin);
        ps.setString(5,stateName);
        ps.setInt(6,code);
        try{
            ps.executeUpdate();
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public static ObservableList<Buyer> loadData() {
        //buyerList.clear();
        ObservableList<Buyer> buyerList = FXCollections.observableArrayList();
        try {
            conn = DriverManager.getConnection(url, user, password);
            String sql = "SELECT buyer_id, buyerName, mobileNumber, address, gstUin, stateName, code FROM buyers";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                buyerList.add(new Buyer(
                        rs.getString("buyerName"),
                        rs.getLong("mobileNumber"),
                        rs.getString("address"),
                        rs.getString("gstUin"),
                        rs.getString("stateName"),
                        rs.getInt("code"),
                        rs.getInt("buyer_id")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return buyerList;
    }

    public static int getBuyerIdByMobile(String buyerName, long mobileNumber) {
        String sql = "SELECT buyer_id FROM buyers WHERE mobileNumber = ? AND buyerName = ?";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, mobileNumber);
            ps.setString(2,buyerName);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("buyer_id"); // get the id
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // return -1 if not found
    }


    public static void updateBuyer(int buyer_id, String buyerName, long mobileNumber, String address, String gstin, String stateName,int code) {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "UPDATE buyers SET buyerName=?, mobileNumber=?, address=?, gstUin=?, stateName=?, code=? WHERE buyer_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, buyerName);
            ps.setLong(2,mobileNumber);
            ps.setString(3, address);
            ps.setString(4, gstin);
            ps.setString(5, stateName);
            ps.setInt(6, code);
            ps.setInt(7,buyer_id);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public static void deleteBuyerByID(int buyer_id) {
        try {
            conn = DriverManager.getConnection(url, user, password);
            String sql = "DELETE FROM buyers WHERE buyer_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, buyer_id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static ObservableList<Buyer> getAllBuyers() {
        ObservableList<Buyer> list = FXCollections.observableArrayList();
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "SELECT * FROM buyers";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) {
                list.add(new Buyer(
                        rs.getString("buyerName"),
                        rs.getLong("mobileNumber"),
                        rs.getString("address"),
                        rs.getString("gstUin"),
                        rs.getString("stateName"),
                        rs.getInt("code"),
                        rs.getInt("buyer_id")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static Buyer getBuyerByName(String buyerName) {
        Buyer buyer = null;

        String query = "SELECT * FROM buyers WHERE buyerName = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, buyerName);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String buyerN = rs.getString("buyerName");
                Long mobileNumber = rs.getLong("mobileNumber");
                String address = rs.getString("address");
                String gstin = rs.getString("gstUin");
                String stateName = rs.getString("stateName");
                Integer code = rs.getInt("code");
                Integer buyer_id = rs.getInt("buyer_id");

                // Create a Buyer object with all fields
                buyer = new Buyer(buyerN, mobileNumber, address, gstin, stateName, code, buyer_id);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return buyer;
    }

    public static Buyer getBuyerByNameAndMobile(String buyerName, long mobileNumber) {
        Buyer buyer = null;
        String sql = "SELECT * FROM buyers WHERE buyerName = ? AND mobileNumber = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, buyerName);
            stmt.setLong(2, mobileNumber);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                buyer = new Buyer(
                        rs.getString("buyerName"),
                        rs.getLong("mobileNumber"),
                        rs.getString("address"),
                        rs.getString("gstUin"),
                        rs.getString("stateName"),
                        rs.getInt("code")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return buyer;
    }


}
