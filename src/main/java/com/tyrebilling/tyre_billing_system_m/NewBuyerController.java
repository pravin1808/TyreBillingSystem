package com.tyrebilling.tyre_billing_system_m;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

import java.io.IOException;

public class NewBuyerController {

    @FXML
    public Button Back;
    public Button buyerDetailsButton;
    public Button ProductDetailsButton;
    public Button BillingButton;

    @FXML
    public TextField buyerName;
    public TextField mobileNumber;
    public TextField address;
    public TextField gstUinNumber;
    public TextField stateName;
    public TextField code;
    public Label storeText;
    public Button submitBuyer;


    private Stage stage;
    private Scene scene;
    private Parent root;

    static final String GSTIN_REGEX = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$";

    public void initialize(){
        buyerName.setOnAction(event -> mobileNumber.requestFocus());
        mobileNumber.setOnAction(event -> address.requestFocus());
        address.setOnAction(event -> gstUinNumber.requestFocus());
        gstUinNumber.setOnAction(event -> stateName.requestFocus());
        stateName.setOnAction(event -> code.requestFocus());
        code.setOnAction(event -> submitBuyer.fire());
    }

    public void storeBuyerData(ActionEvent event) throws IOException, SQLException {
        String buyerName1 = buyerName.getText();
        String mobileNumber1 = mobileNumber.getText();
        String address1 = address.getText();
        String gstUNumber = gstUinNumber.getText();
        String stateName1 = stateName.getText();
        String code1 = code.getText();
        int code2 = 0;
        long mobileNumber2 = 0;
        if(buyerName1.isEmpty() || mobileNumber1.isEmpty()) {
            storeText.setText("Name and Mobile Number Are Required!");
            return;
        }
        if(mobileNumber1.length()!=10){
            storeText.setText("Mobile Number must contain 10 digits Only");
            return;
        }
        if((!(mobileNumber1.charAt(0)=='6' || mobileNumber1.charAt(0)=='7' || mobileNumber1.charAt(0)=='8' || mobileNumber1.charAt(0)=='9'))){
            storeText.setText("Mobile Number Invalid !!!");
            return;
        }
        if(!gstUNumber.isEmpty()) {
            if (!gstUNumber.matches(GSTIN_REGEX)) {
                storeText.setText("Invalid GSTIN");
                return;
            }
        }
        if(!code.getText().isEmpty()){
            try {
                code2 = Integer.parseInt(code1);
            }catch (NumberFormatException e){
                storeText.setText("Only Numbers are Allowed in Code Section");
                return;
            }
        }
        try{
            mobileNumber2 = Long.parseLong(mobileNumber1);
        }catch(NumberFormatException e){
            storeText.setText("Only Numbers are Allowed in Mobile Number and Code Section");
            return;
        }

        if(BuyerJDBC.buyerExists(mobileNumber2)) {
            storeText.setText("Buyer With The Provided Mobile Number Exists Already");
            return;
        }else{
            BuyerJDBC.NewBuyer(buyerName1, mobileNumber2, address1, gstUNumber, stateName1, code2);
        }
        switchToBuyerDetails(event);
    }

    public void clearAllFields() {
        buyerName.clear();
        mobileNumber.clear();
        address.clear();
        gstUinNumber.clear();
        stateName.clear();
        code.clear();
    }


    @FXML
    public void switchToHelloNew(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("hello-view.fxml"));
        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
        stage.setTitle("Akhil Enterprises");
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

    public void switchToBilling(ActionEvent event) throws  IOException{
        root = FXMLLoader.load(getClass().getResource("BillingProducts.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setTitle("Billing Products");
        stage.setScene(scene);
        stage.show();
    }
}

