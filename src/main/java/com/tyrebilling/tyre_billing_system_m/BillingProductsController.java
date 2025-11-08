package com.tyrebilling.tyre_billing_system_m;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import javafx.application.Platform;
import javafx.util.converter.FloatStringConverter;
import javafx.util.converter.FormatStringConverter;
import javafx.util.converter.IntegerStringConverter;

import java.io.FileNotFoundException;
import java.sql.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static com.tyrebilling.tyre_billing_system_m.NewBuyerController.GSTIN_REGEX;

public class BillingProductsController {

    static final String url ="jdbc:postgresql://localhost:5432/tyre_shop";
    static final String user = "postgres";
    static final String password = "Akhil";

    static Connection conn;

    public Button BillingButton;
    public TextField buyerNameField;
    public TextField mobileNumberField;
    public TextField addressField;
    public TextField gstinField;
    public TextField stateNameField;
    public TextField codeField;
    public Label textLabel;
    public TextField descField;
    public TextField sizeField;
    public TextField hsnField;
    public TextField gstField;
    public TextField rate_gst_Field;
    public TextField quantityField;
    public TextField quantityAvailableField;
    public Label textLabel1;
    public Label totalBillLabel;
    public Button printButton;
    public TextField searchBuyer;
    public Button addProductForBill;
    public TextField searchProduct;


    @FXML
    private Stage stage;
    private Scene scene;
    private Parent root;

    public Button Back;
    public Button buyerDetailsButton;
    public Button ProductDetailsButton;

    public ComboBox<String> paymentMethodCombo = new ComboBox<>();
    public ObservableList<String> payMethList = FXCollections.observableArrayList("Cash","Online");

    @FXML
    private TableView<Product> billTable;
    @FXML
    private TableColumn<Product, String> srNumber;
    @FXML
    private TableColumn<Product, String> descColumn;
    @FXML
    private TableColumn<Product, String> sizeColumn;
    @FXML
    private TableColumn<Product, String> hsnColumn;
    @FXML
    private TableColumn<Product, Integer> gstColumn;
    @FXML
    private TableColumn<Product, Float> rateColumn;
    @FXML
    private TableColumn<Product, Float> rate_gstColumn;
    @FXML
    private TableColumn<Product, Integer> quantityColumn;
    @FXML
    private TableColumn<Product, Float> amountColumn;
    @FXML
    private TableColumn<Product, Void> updateColumn;

    private ObservableList<Product> products;

    private float total_Amount = 0.0f;
    private static final String GSTIN_REGEX = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$";
    int ifExternalP=0;

    private Popup popup;
    private ListView<String> buyerList;

    private Popup popup1;
    private ListView<String> productList;

    public ObservableList<Buyer> list = FXCollections.observableArrayList();

    public ObservableList<Product> list1 = FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        loadBuyers();

        buyerList = new ListView<>();
        popup = new Popup();
        popup.getContent().add(buyerList);
        buyerList.setPrefWidth(200);
        buyerList.setPrefHeight(150);
        popup.setAutoHide(true);

        searchBuyer.textProperty().addListener((obs, oldText, newText) -> {
            String text = newText.trim();
            if (text.isEmpty()) {
                popup.hide();
                return;
            }

            List<String> matches = list.stream()
                    .filter(b -> b.getBuyerName().toLowerCase().contains(text.toLowerCase()) ||
                            String.valueOf(b.getMobileNumber()).contains(text))
                    .map(b -> b.getBuyerName() + " (" + b.getMobileNumber() + ")")
                    .limit(10)
                    .toList();


            if (matches.isEmpty()) {
                popup.hide();
            } else {
                buyerList.getItems().setAll(matches);
                if (!popup.isShowing()) {
                    double x = searchBuyer.localToScreen(searchBuyer.getBoundsInLocal()).getMinX();
                    double y = searchBuyer.localToScreen(searchBuyer.getBoundsInLocal()).getMaxY();
                    popup.show(searchBuyer, x, y);
                }
                // set width if needed
                buyerList.setPrefWidth(searchBuyer.getWidth());
            }
        });

        // --- Key navigation ---
        searchBuyer.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case DOWN -> {
                    if (!buyerList.getItems().isEmpty()) {
                        buyerList.requestFocus();
                        buyerList.getSelectionModel().selectFirst();
                    }
                }
                case ESCAPE -> popup.hide();
                default -> {
                    // do nothing; let TextField handle LEFT/RIGHT etc.
                }
            }
        });

        buyerList.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case ENTER -> {
                    String selected = buyerList.getSelectionModel().getSelectedItem();
                    if (selected != null) {
                        searchBuyer.setText(selected);

                        // Extract both
                        String buyerName = selected.substring(0, selected.indexOf('(')).trim();
                        long mobileNumber = Long.parseLong(selected.substring(selected.indexOf('(') + 1, selected.indexOf(')')).trim());

                        Buyer buyer1 = BuyerJDBC.getBuyerByNameAndMobile(buyerName, mobileNumber);

                        buyerNameField.setText(buyer1.getBuyerName());
                        mobileNumberField.setText(String.valueOf(buyer1.getMobileNumber()));
                        addressField.setText(buyer1.getAddress());
                        gstinField.setText(buyer1.getGstin());
                        stateNameField.setText(buyer1.getStateName());
                        int code = buyer1.getCode();
                        codeField.setText(code == 0 ? "-" : String.valueOf(code));
                        popup.hide();
                    }

                }
                case ESCAPE -> popup.hide();
                case UP -> {
                    if (buyerList.getSelectionModel().getSelectedIndex() == 0) {
                        searchBuyer.requestFocus();
                    }
                }
            }
        });

        // When a buyer is clicked
        buyerList.setOnMouseClicked(e -> {
            String selected = buyerList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                searchBuyer.setText(selected);

                // Extract both
                String buyerName = selected.substring(0, selected.indexOf('(')).trim();
                long mobileNumber = Long.parseLong(selected.substring(selected.indexOf('(') + 1, selected.indexOf(')')).trim());

                Buyer buyer1 = BuyerJDBC.getBuyerByNameAndMobile(buyerName, mobileNumber);

                buyerNameField.setText(buyer1.getBuyerName());
                mobileNumberField.setText(String.valueOf(buyer1.getMobileNumber()));
                addressField.setText(buyer1.getAddress());
                gstinField.setText(buyer1.getGstin());
                stateNameField.setText(buyer1.getStateName());
                int code = buyer1.getCode();
                codeField.setText(code == 0 ? "-" : String.valueOf(code));
                popup.hide();
            }

        });

        loadProducts();

        productList = new ListView<>();
        popup1 = new Popup();
        popup1.getContent().add(productList);
        productList.setPrefWidth(200);
        productList.setPrefHeight(150);
        popup1.setAutoHide(true);

        searchProduct.textProperty().addListener((obs, oldText, newText) -> {
            String text = newText.trim();
            if (text.isEmpty()) {
                popup1.hide();
                return;
            }

            List<String> matches = list1.stream()
                    .filter(p -> p.getDescription().toLowerCase().contains(text.toLowerCase()) ||
                            String.valueOf(p.getSize()).contains(text))
                    .map(p -> p.getDescription() + " (" + p.getSize() + ")")
                    .limit(10)
                    .toList();

            if (matches.isEmpty()) {
                popup1.hide();
            } else {
                productList.getItems().setAll(matches);
                if (!popup1.isShowing()) {
                    double x = searchProduct.localToScreen(searchProduct.getBoundsInLocal()).getMinX();
                    double y = searchProduct.localToScreen(searchProduct.getBoundsInLocal()).getMaxY();
                    popup1.show(searchProduct, x, y);
                }
                // set width if needed
                productList.setPrefWidth(searchProduct.getWidth());
            }
        });

        searchProduct.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case DOWN -> {
                    if (!productList.getItems().isEmpty()) {
                        productList.requestFocus();
                        productList.getSelectionModel().selectFirst();
                    }
                }
                case ESCAPE -> popup1.hide();
                case LEFT -> popup1.hide();
                case RIGHT -> popup1.hide();
                default -> {
                    // do nothing; let TextField handle LEFT/RIGHT etc.
                }
            }
        });

        productList.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case ENTER -> {
                    String selected = productList.getSelectionModel().getSelectedItem();
                    if (selected != null) {
                        searchProduct.setText(selected);
                        String description = getDescription(selected);
                        String size = getSize(selected);
                        Product product = ProductJDBC.getProductByDescriptionAndSize(description,size);
                        quantityAvailableField.setText(String.valueOf(ProductJDBC.getAvailableQuantity(description,size)));
                        descField.setText(product.getDescription());
                        sizeField.setText(product.getSize());
                        int hsn = product.getHSN_Number();
                        hsnField.setText(hsn == 0 ? "-" : String.valueOf(hsn));
                        gstField.setText(String.valueOf(product.getGST()));
                        popup1.hide();
                        rate_gst_Field.requestFocus();
                    }
                }
                case ESCAPE -> popup1.hide();
                case UP -> {
                    if (productList.getSelectionModel().getSelectedIndex() == 0) {
                        searchProduct.requestFocus();
                    }
                }
            }
        });

        productList.setOnMouseClicked(e -> {
            String selected = productList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                searchProduct.setText(selected);
                String description = getDescription(selected);
                String size = getSize(selected);
                Product product = ProductJDBC.getProductByDescriptionAndSize(description,size);
                quantityAvailableField.setText(String.valueOf(ProductJDBC.getAvailableQuantity(description,size)));
                //String desc1 = product.getDescription();
                //descField.setText((desc1 == null || desc1.trim().isEmpty()) ? "-" : desc1);

                descField.setText(product.getDescription());
                sizeField.setText(product.getSize());
                int hsn = product.getHSN_Number();
                hsnField.setText(hsn == 0 ? "-" : String.valueOf(hsn));
                gstField.setText(String.valueOf(product.getGST()));
                popup1.hide();
                rate_gst_Field.requestFocus();
            }
        });

        updateTotalBill();

        //Loading Table
        products = FXCollections.observableArrayList();
        billTable.setItems(products);
        billTable.setEditable(true);

        srNumber.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(String.valueOf(billTable.getItems().indexOf(cellData.getValue()) + 1))
        );

        descColumn.setCellValueFactory(new PropertyValueFactory<Product, String>("description"));
        sizeColumn.setCellValueFactory(new PropertyValueFactory<Product, String>("size"));
        hsnColumn.setCellValueFactory(cellData -> {
            int hsn = cellData.getValue().getHSN_Number();
            String displayValue = (hsn == 0) ? "-" : String.valueOf(hsn);
            return new ReadOnlyStringWrapper(displayValue);
        });
        gstColumn.setCellValueFactory(new PropertyValueFactory<Product, Integer>("GST"));
        rateColumn.setCellValueFactory(new PropertyValueFactory<Product, Float>("rate"));
        rate_gstColumn.setCellValueFactory(new PropertyValueFactory<Product, Float>("rate_gst"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<Product, Integer>("quantity_To_Sell"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<Product, Float>("amount"));

        updateColumn.setCellFactory(call -> new TableCell<>() {
            private final Button btn = new Button("Update");

            {
                btn.setOnAction(event -> {
                    Product product = getTableView().getItems().get(getIndex());
                    Float rate_gst = product.getRate_gst();
                    Integer gst = product.getGST();
                    Integer quantity_To_Sell = product.getQuantity_To_Sell();

                    Float rate = ((rate_gst*100f)/(gst+100f));
                    Float amount = rate_gst * quantity_To_Sell;

                    product.setRate(rate);
                    product.setAmount(amount);
                    updateTotalBill();
                    billTable.refresh();

                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        billTable.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.DELETE) {
                Product selected = billTable.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    products.remove(selected);
                    updateTotalBill();
                }
            }
        });

        rate_gstColumn.setCellFactory(TextFieldTableCell.forTableColumn(new FloatStringConverter()));
        rate_gstColumn.setOnEditCommit(event -> {
            Product product = event.getRowValue();
            product.setRate_GST(event.getNewValue());
            billTable.refresh();

        });




        quantityColumn.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        quantityColumn.setOnEditCommit(event -> {
            Product product = event.getRowValue();
            String selected_Product = product.getDescription();
            String size = product.getSize();

            if (event.getNewValue() < ProductJDBC.getAvailableQuantity(selected_Product,size)) {
                product.setQuantity_To_Sell(event.getNewValue());
                billTable.refresh();
            } else {
                Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
                alert1.setTitle("Incorrect Information");
                alert1.setHeaderText(null);
                alert1.setContentText("Selling Quantity can't be greater than Available Quantity\nAvailable Quantity : "+ProductJDBC.getAvailableQuantity(selected_Product,size));
                alert1.showAndWait();
                return;
            }

            billTable.refresh();

        });

        buyerNameField.setOnAction(event -> mobileNumberField.requestFocus());
        mobileNumberField.setOnAction(event -> addressField.requestFocus());
        addressField.setOnAction(event -> gstinField.requestFocus());
        gstinField.setOnAction(event -> stateNameField.requestFocus());
        stateNameField.setOnAction(event -> codeField.requestFocus());

        rate_gst_Field.setOnAction(event1 -> quantityField.requestFocus());
        quantityField.setOnAction(event1 -> quantityAvailableField.requestFocus());
        quantityAvailableField.setOnAction(event1 -> addProductForBill.fire());

        paymentMethodCombo.setItems(payMethList);
    }

    public String getDescription(String selected){
        for(int i=0;i<selected.length()-2;i++){
            if(selected.charAt(i)=='('){
                if(selected.charAt(i+1)=='0' || selected.charAt(i+1)=='1' || selected.charAt(i+1)=='2' || selected.charAt(i+1)=='3' || selected.charAt(i+1)=='4' || selected.charAt(i+1)=='5' || selected.charAt(i+1)=='6' || selected.charAt(i+1)=='7' || selected.charAt(i+1)=='8' || selected.charAt(i+1)=='9'){
                    return selected.substring(0,i-1);
                }
            }
        }
        return "f";
    }

    public String getSize(String selected){
        int index=0;
        for(int i=0;i<selected.length()-2;i++){
            if(selected.charAt(i)=='('){
                if(selected.charAt(i+1)=='0' || selected.charAt(i+1)=='1' || selected.charAt(i+1)=='2' || selected.charAt(i+1)=='3' || selected.charAt(i+1)=='4' || selected.charAt(i+1)=='5' || selected.charAt(i+1)=='6' || selected.charAt(i+1)=='7' || selected.charAt(i+1)=='8' || selected.charAt(i+1)=='9'){
                    return selected.substring(i+1,selected.length()-1);
                }
            }
        }
        return "-1";
    }

    private void updateTotalBill() {
        calculateTotalBill();
        totalBillLabel.setText(String.format(" %.2f", total_Amount));
    }

    private void calculateTotalBill() {
        total_Amount = 0;
        int size = billTable.getItems().size();
        for (int i = 0; i < size; i++) {
            Float amount = billTable.getItems().get(i).getAmount();
            if (amount != null) {
                total_Amount += amount;
            }
        }
    }


    public void addExternalProduct(ActionEvent event) {
        ifExternalP = 1;
        descField.setEditable(true);
        sizeField.setEditable(true);
        hsnField.setEditable(true);
        gstField.setEditable(true);
        quantityAvailableField.setEditable(true);
        descField.requestFocus();
        descField.setOnAction(event1 -> sizeField.requestFocus());
        sizeField.setOnAction(event1 -> hsnField.requestFocus());
        hsnField.setOnAction(event1 -> gstField.requestFocus());
        gstField.setOnAction(event1 -> rate_gst_Field.requestFocus());
        rate_gst_Field.setOnAction(event1 -> quantityField.requestFocus());
        quantityField.setOnAction(event1 -> quantityAvailableField.requestFocus());
        quantityAvailableField.setOnAction(event1 -> addProductForBill.fire());
    }

    public void addProductForBilling(ActionEvent event) throws SQLException {

        if (rate_gst_Field.getText().isEmpty() || quantityField.getText().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Incorrect Information");
            alert.setHeaderText(null);
            alert.setContentText("Fill Rate and Quantity");
            alert.showAndWait();
            return;
        } else {
            textLabel1.setText("");
        }


        if(gstField.getText().isEmpty()){
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Incorrect Information");
            alert.setHeaderText(null);
            alert.setContentText("Fill GST");
            alert.showAndWait();
            return;
        }

        if(sizeField.getText().isEmpty()){
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Incorrect Information");
            alert.setHeaderText(null);
            alert.setContentText("Provide Size");
            alert.showAndWait();
            return;
        }


        try{
            if(Float.parseFloat(rate_gst_Field.getText()) <= 0){
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Incorrect Information");
                alert.setHeaderText(null);
                alert.setContentText("Rate Can't Be Less Than Zero OR Zero");
                alert.showAndWait();
                return;
            }
        }catch (NumberFormatException e){
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Incorrect Information");
            alert.setHeaderText(null);
            alert.setContentText("Not a valid Rate");
            alert.showAndWait();
            return;
        }

        try{
            if(Integer.parseInt(quantityField.getText()) <= 0){
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Incorrect Information");
                alert.setHeaderText(null);
                alert.setContentText("Quantity Can't Be Less Than Zero OR Zero");
                alert.showAndWait();
                return;
            }
        }catch (NumberFormatException e){
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Incorrect Information");
            alert.setHeaderText(null);
            alert.setContentText("Not a valid Quantity");
            alert.showAndWait();
            return;
        }

        try {
            if (quantityAvailableField.getText().isEmpty() || Integer.parseInt(quantityAvailableField.getText()) <= 0) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Incorrect Information");
                alert.setHeaderText(null);
                alert.setContentText("Available Quantity Can't Be Less Than Zero OR Zero");
                alert.showAndWait();
                return;
            } else {
                textLabel1.setText("");
            }
        }catch (NumberFormatException e){
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Incorrect Information");
            alert.setHeaderText(null);
            alert.setContentText("Not a valid Available Quantity");
            alert.showAndWait();
            return;
        }
        if (Integer.parseInt(quantityField.getText()) > Integer.parseInt(quantityAvailableField.getText())) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Incorrect Information");
            alert.setHeaderText(null);
            alert.setContentText("Selling Quantity is greater than Available Quantity");
            alert.showAndWait();
            return;
        } else {
            textLabel1.setText("");
        }

        for (Product newList : products) {
            if (descField.getText().equals(newList.getDescription()) && sizeField.getText().equals(newList.getSize())) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Incorrect Information");
                alert.setHeaderText(null);
                alert.setContentText("The Provided Product Is Already Present In The Bill");
                alert.showAndWait();
                return;
            } else {
                textLabel1.setText("");
            }
        }


        String desc = descField.getText();
        String size = sizeField.getText();
        String hsn = hsnField.getText();
        String gst = gstField.getText();
        String quantityAvailable = quantityAvailableField.getText();

        String quantity = quantityField.getText();
        String rate_gst = rate_gst_Field.getText();
        Integer hsn1 = 0;
        Integer quantity1 = 0;
        Float rate_gst1 = 0f;
        Float gst1 = 0f;
        Integer quantityAvailable1 = 0;

        if(hsnField.getText().equals("-")){
            hsn1 = 0;
        }
        else {
            try {
                hsn1 = Integer.parseInt(hsn);
            } catch (NumberFormatException e) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Incorrect Information");
                alert.setHeaderText(null);
                alert.setContentText("Provide a Number or '-' !");
                alert.showAndWait();
                return;
            }
        }

        try {
            quantity1 = Integer.parseInt(quantity);
            rate_gst1 = Float.parseFloat(rate_gst);
            gst1 = Float.parseFloat(gst);
            quantityAvailable1 = Integer.parseInt(quantityAvailable);
        }catch (NumberFormatException e){
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Incorrect Information");
            alert.setHeaderText(null);
            alert.setContentText("The Provided Numbers Are Wrong !");
            alert.showAndWait();
            return;
        }

        if(gst1==18.0 || gst1==28.0){

        }else{
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Incorrect Information");
            alert.setHeaderText(null);
            alert.setContentText("GST should be 18 or 28 Only !");
            alert.showAndWait();
            return;
        }

        Float rate = ((rate_gst1*100f)/(gst1+100f));
        Float total_Amount = rate_gst1*quantity1;

        Integer gst2 = gst1.intValue();

        Product product = new Product(desc, size, hsn1, gst2, rate, rate_gst1, quantity1, total_Amount);

        if(ifExternalP==1){
            ProductJDBC.newProduct(desc,size,hsn1,gst2,quantityAvailable1);
        }
        ifExternalP=0;

        products.add(product);

        descField.clear();
        sizeField.clear();
        hsnField.clear();
        gstField.clear();
        rate_gst_Field.clear();
        quantityField.clear();
        quantityAvailableField.clear();

        descField.setEditable(false);
        sizeField.setEditable(false);
        hsnField.setEditable(false);
        gstField.setEditable(false);
        quantityAvailableField.setEditable(false);
        updateTotalBill();
        searchProduct.requestFocus();


    }

    public void loadBuyers() {
        try {
            conn = DriverManager.getConnection(url, user, password);
            String sql = "SELECT buyerName,mobileNumber FROM buyers";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                list.add(new Buyer(
                        rs.getString("buyerName"),
                        rs.getLong("mobileNumber")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void loadProducts() {
        try {
            conn = DriverManager.getConnection(url, user, password);
            String sql = "SELECT description,size FROM products";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                list1.add(new Product(
                        rs.getString("description"),
                        rs.getString("size")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void printTotalBill(ActionEvent event) throws IOException, SQLException {

        try {
            if (paymentMethodCombo.getValue().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Select Payment Method");
                alert.setHeaderText(null);
                alert.setContentText("Please Select a Payment Method !");
                alert.showAndWait();
                return;
            }
        }catch (Exception e){
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Select Payment Method");
            alert.setHeaderText(null);
            alert.setContentText("Please Select a Payment Method !");
            alert.showAndWait();
            return;
        }

        if(buyerNameField.getText().isEmpty()){
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Select a Buyer");
            alert.setHeaderText(null);
            alert.setContentText("Please Select a Buyer First !");
            alert.showAndWait();
            return;
        }
        if(products.isEmpty()){
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Select Products");
            alert.setHeaderText(null);
            alert.setContentText("Please Select a Product To Bill");
            alert.showAndWait();
            return;
        }

        String buyerName = buyerNameField.getText();
        String mobileNumber = mobileNumberField.getText();
        String gstIn = gstinField.getText();
        String payMethod = paymentMethodCombo.getValue();

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Bill");
        alert.setHeaderText("Continue To Bill?");
        alert.setContentText("Are You Sure To Bill?");
        Optional<ButtonType> result = alert.showAndWait();
        if(result.isPresent() && result.get() == ButtonType.OK) {
            try {
                InvoiceGenerator.invoiceGenerator(buyerName, mobileNumber, gstIn,  products, total_Amount, payMethod);
                ProductJDBC.reduceQuantity(products);
            }catch (FileNotFoundException | SQLException e){
                Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
                alert1.setTitle("Incorrect Information");
                alert1.setHeaderText(null);
                alert1.setContentText("Something Went Wrong. Unable To Generate Invoice");
                alert1.showAndWait();
                return;
            }
            root = FXMLLoader.load(getClass().getResource("BillingProducts.fxml"));
            stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setTitle("Billing Products");
            stage.setScene(scene);
            stage.show();
        }
    }

    public void addNewBuyer(ActionEvent event) throws SQLException {
        String buyerName = buyerNameField.getText();
        String mobileNumber = mobileNumberField.getText();
        String address = addressField.getText();
        String gstIn = gstinField.getText();
        String stateName = stateNameField.getText();
        String code = codeField.getText();

        int code2 = 0;
        long mobileNumber2 = 0;
        if(buyerName.isEmpty() || mobileNumber.isEmpty()){
            Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
            alert1.setTitle("Incorrect Information");
            alert1.setHeaderText(null);
            alert1.setContentText("Buyer Name and Mobile Number Are Required!");
            alert1.showAndWait();
            return;
        }

        if(mobileNumber.length()!=10){
            Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
            alert1.setTitle("Incorrect Information");
            alert1.setHeaderText(null);
            alert1.setContentText("Mobile Number must contain 10 digits Only");
            alert1.showAndWait();
            return;
        }
        if((!(mobileNumber.charAt(0)=='6' || mobileNumber.charAt(0)=='7' || mobileNumber.charAt(0)=='8' || mobileNumber.charAt(0)=='9'))){
            Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
            alert1.setTitle("Incorrect Information");
            alert1.setHeaderText(null);
            alert1.setContentText("Mobile Number Invalid!");
            alert1.showAndWait();
            return;
        }

        if(!gstIn.isEmpty()) {
            if (!gstIn.matches(GSTIN_REGEX)) {
                Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
                alert1.setTitle("Incorrect Information");
                alert1.setHeaderText(null);
                alert1.setContentText("Invalid GSTIN!");
                alert1.showAndWait();
                return;
            }
        }

        if(!codeField.getText().isEmpty()){
            try {
                code2 = Integer.parseInt(code);
            }catch (NumberFormatException e){
                Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
                alert1.setTitle("Incorrect Information");
                alert1.setHeaderText(null);
                alert1.setContentText("Only Numbers Are Allowed in code Number!");
                alert1.showAndWait();
                return;
            }
        }
        try{
            mobileNumber2 = Long.parseLong(mobileNumber);
        }catch(NumberFormatException e){
            Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
            alert1.setTitle("Incorrect Information");
            alert1.setHeaderText(null);
            alert1.setContentText("Only Numbers Are Allowed in Mobile Number!");
            alert1.showAndWait();
            return;
        }
        if(BuyerJDBC.buyerExists(mobileNumber2)) {
            Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
            alert1.setTitle("Incorrect Information");
            alert1.setHeaderText(null);
            alert1.setContentText("A Buyer Exists With The Same Mobile Number Already!");
            alert1.showAndWait();
            return;
        }else{
            BuyerJDBC.NewBuyer(buyerName, mobileNumber2, address, gstIn, stateName, code2);
            Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
            alert1.setTitle("Success");
            alert1.setHeaderText(null);
            alert1.setContentText("Buyer Successfully Added");
            alert1.showAndWait();
        }
    }


    public void switchToHelloNew(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("hello-view.fxml"));
        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
        stage.setTitle("AKHIL ENTERPRISES");
        stage.setScene(scene);
        stage.show();
    }

    public void switchToNewBuyer(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("NewBuyer.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
        stage.setTitle("New Buyer");
        stage.setScene(scene);
        stage.show();

    }

    public void switchToBuyerDetails(ActionEvent event) throws IOException{
        root = FXMLLoader.load(getClass().getResource("BuyerDetails.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
        stage.setTitle("Buyer Details");
        stage.setScene(scene);
        stage.show();
    }

    public void switchToProductDetails(ActionEvent event) throws  IOException{
        root = FXMLLoader.load(getClass().getResource("ProductDetails.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
        stage.setTitle("Product Details");
        stage.setScene(scene);
        stage.show();
    }

    public void billProduct(Buyer selected) {
        initialize();
        searchBuyer.setText(selected.getBuyerName());
        buyerNameField.setText(selected.getBuyerName());
        mobileNumberField.setText(String.valueOf(selected.getMobileNumber()));
        addressField.setText(selected.getAddress());
        gstinField.setText(selected.getGstin());
        stateNameField.setText(selected.getStateName());
        int code = selected.getCode();
        codeField.setText(code == 0 ? "" : String.valueOf(code));
    }

    public void refreshPage(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("BillingProducts.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setTitle("Billing Products");
        stage.setScene(scene);
        stage.show();
    }
}
