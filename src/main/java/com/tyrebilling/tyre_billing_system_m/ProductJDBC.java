package com.tyrebilling.tyre_billing_system_m;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;

import java.sql.*;

public class ProductJDBC {
    static final String url ="jdbc:postgresql://localhost:5432/tyre_shop";
    static final String user = "postgres";
    static final String password = "Akhil";

    static Connection conn;

    public static int getProductIDByDescription(String description, String size){
        String sql = "SELECT product_id FROM products WHERE description = ? AND size = ?";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, description);
            ps.setString(2,size);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("product_id"); // get the id
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public static void newProduct(String description, String size, int HSN_Number, int GST, int quantity) throws SQLException {
        try{
            conn = DriverManager.getConnection(url, user, password);
        }catch (SQLException e){
            e.printStackTrace();
        }

        String sql = "INSERT INTO products (description, size, HSN_Number, GST, quantity) VALUES (?,?,?,?,?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1,description);
        ps.setString(2,size);
        ps.setInt(3,HSN_Number);
        ps.setInt(4,GST);
        ps.setInt(5,quantity);
        try{
            ps.executeUpdate();
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    public static ObservableList<Product> loadData() throws SQLException {
        ObservableList<Product> productList = FXCollections.observableArrayList();
        try{
            conn = DriverManager.getConnection(url, user, password);
            String sql = "SELECT description, size, HSN_Number, GST, quantity, product_id FROM products";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while(rs.next()){
                productList.add(new Product(
                        rs.getString("description"),
                        rs.getString("size"),
                        rs.getInt("HSN_Number"),
                        rs.getInt("GST"),
                        rs.getInt("quantity"),
                        rs.getInt("product_id")
                ));

            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return productList;
    }

    public static void deleteProductByProductID(int product_id){
        try{
            conn = DriverManager.getConnection(url, user, password);
            String sql = "DELETE FROM products WHERE product_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, product_id);
            ps.executeUpdate();
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public static void updateProduct(int product_id, String description, String size, int HSN_Number, int GST, int quantity){
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "UPDATE products SET description=?, size=?, HSN_Number=?, GST=?, quantity=? WHERE product_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1,description);
            ps.setString(2,size);
            ps.setInt(3,HSN_Number);
            ps.setInt(4,GST);
            ps.setInt(5,quantity);
            ps.setInt(6,product_id);
            ps.executeUpdate();
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public static ObservableList<Product> getAllProducts() {
        ObservableList<Product> list = FXCollections.observableArrayList();
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            String sql = "SELECT * FROM products";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) {
                list.add(new Product(
                        rs.getString("description"),
                        rs.getString("size"),
                        rs.getInt("HSN_Number"),
                        rs.getInt("GST"),
                        rs.getInt("quantity"),
                        rs.getInt("product_id")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }


    public static Product getProductByDescription(String description) {
        Product product = null;

        String query = "SELECT * FROM products WHERE description = ?";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, description);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String desc = rs.getString("description");
                String size = rs.getString("size");
                Integer hsn = rs.getInt("HSN_Number");
                Integer gst = rs.getInt("GST");
                product = new Product(desc, size, hsn, gst);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return product;
    }

    public static int getAvailableQuantity(String description, String size) {
        try{
            conn = DriverManager.getConnection(url,user,password);
            String sql = "SELECT quantity FROM products WHERE description = ? AND size = ?";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1,description);
            ps.setString(2,size);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("quantity"); // get the id
            }
        }catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public static void reduceQuantity(ObservableList<Product> partialList) {
        try{
            conn = DriverManager.getConnection(url, user, password);
            String sql = "UPDATE products SET quantity = quantity - ? WHERE description = ? AND size = ?";
            PreparedStatement ps = conn.prepareStatement(sql);

            for(Product partialList1 : partialList){
                ps.setInt(1, partialList1.getQuantity_To_Sell());
                ps.setString(2, partialList1.getDescription());
                ps.setString(3,partialList1.getSize());
                ps.executeUpdate();
            }


        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public static Product getProductByDescriptionAndSize(String description, String size) {
        Product product = null;

        String query = "SELECT * FROM products WHERE description = ? AND size = ?";
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, description);
            ps.setString(2,size);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String desc = rs.getString("description");
                String size1 = rs.getString("size");
                Integer hsn = rs.getInt("HSN_Number");
                Integer gst = rs.getInt("GST");
                product = new Product(desc, size1, hsn, gst);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return product;
    }

    public static int getInvoiceNumber()throws SQLException{
        int invoiceNo = 0;
        try{
            conn = DriverManager.getConnection(url, user, password);
        }catch(SQLException e){
            e.printStackTrace();
        }
        conn.setAutoCommit(false);

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT current_number FROM invoice_number FOR UPDATE")) {

            if (rs.next()) {
                invoiceNo = rs.getInt("current_number");
            }

            int nextInvoiceNo = invoiceNo + 1;

            stmt.executeUpdate("UPDATE invoice_number SET current_number = " + nextInvoiceNo);

            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

        return invoiceNo;
    }

    public static void updateInvoiceNumber(int newInvoiceNumber) throws SQLException {
        int invoiceNo = 0;
        try{
            conn = DriverManager.getConnection(url, user, password);
        }catch(SQLException e){
            e.printStackTrace();
        }
        conn.setAutoCommit(false);

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT current_number FROM invoice_number FOR UPDATE")) {

            if (rs.next()) {
                invoiceNo = rs.getInt("current_number");
            }

            stmt.executeUpdate("UPDATE invoice_number SET current_number = " + newInvoiceNumber);

            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}

