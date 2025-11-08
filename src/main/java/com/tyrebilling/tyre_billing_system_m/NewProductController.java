package com.tyrebilling.tyre_billing_system_m;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class NewProductController {

    public Button Back;

    public Button buyerDetailsButton;
    public Button ProductDetailsButton;
    public Button BillingButton;
    public TextField descTextField;
    public TextField HSNTextField;
    public TextField quantityTextField;
    public Button submitButton;
    public Label textLabel;
    public TextField sizeTextField;
    public TextField newGST;

    @FXML
    private Stage stage;
    private Scene scene;
    private Parent root;

    public ComboBox<Integer> gstComboBox = new ComboBox<>();
    public ObservableList<Integer> gstList = FXCollections.observableArrayList(18,28);

    public void initialize(){

        gstComboBox.setItems(gstList);

        descTextField.setOnAction(event -> sizeTextField.requestFocus());
        sizeTextField.setOnAction(event -> HSNTextField.requestFocus());
        HSNTextField.setOnAction(event -> quantityTextField.requestFocus());
        quantityTextField.setOnAction(event -> submitButton.fire());
        newGST.setOnAction(event -> gstList.add(Integer.parseInt(newGST.getText())));
        gstComboBox.setItems(gstList);
    }

    public void submitProduct(ActionEvent event) throws SQLException, IOException {
        String description = descTextField.getText();
        String size = sizeTextField.getText();
        String hsnNumber1 = HSNTextField.getText();
        String gst1 = String.valueOf(gstComboBox.getValue());
        String quantity1 = quantityTextField.getText();
        int hsnNumber2 = 0;
        int gst2 = 0;
        int quantity2 = 0;
        if(size.isEmpty() || gst1.isEmpty() || quantity1.isEmpty()){
            textLabel.setText("Size, GST And Quantity Fields are Compulsory");
            return;
        }
        if(!HSNTextField.getText().isEmpty()){
            try{
                hsnNumber2 = Integer.parseInt(hsnNumber1);
            }catch (NumberFormatException e){
                textLabel.setText("Only Numbers Are Allowed in HSN/SAC Number");
                return;
            }
        }
        try{
            gst2 = Integer.parseInt(gst1);
            quantity2 = Integer.parseInt(quantity1);
        }catch(NumberFormatException e){
            textLabel.setText("Only Numbers Are Allowed in GST and Quantity");
            return;
        }
        if(quantity2<0){
            textLabel.setText("Provide a Positive Quantity");
            return;
        }
        ProductJDBC.newProduct(description,size,hsnNumber2,gst2,quantity2);
        switchToProductDetails(event);
    }

    @FXML
    private void clearAllFields() {
        descTextField.clear();
        sizeTextField.clear();
        HSNTextField.clear();
        quantityTextField.clear();
    }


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

    public void switchToBilling(ActionEvent event) throws IOException{
        root = FXMLLoader.load(getClass().getResource("BillingProducts.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setTitle("Billing Products");
        stage.setScene(scene);
        stage.show();
    }


}

