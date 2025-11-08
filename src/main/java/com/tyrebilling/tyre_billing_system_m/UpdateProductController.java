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
import javafx.stage.Stage;

import java.io.IOException;

public class UpdateProductController {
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
    public TextField addItemTextField;
    public TextField subtractItemTextField;
    public TextField newGST;

    @FXML
    private Stage stage;
    private Scene scene;
    private Parent root;

    private Product product;
    public int product_id;

    public ComboBox<Integer> gstComboBox;
    public ObservableList<Integer> gstList = FXCollections.observableArrayList(18,28);

    public void initialize(){

        gstComboBox.setItems(gstList);

        descTextField.setOnAction(event -> sizeTextField.requestFocus());
        sizeTextField.setOnAction(event -> HSNTextField.requestFocus());
        HSNTextField.setOnAction(event -> addItemTextField.requestFocus());
        addItemTextField.setOnAction(event -> submitButton.fire());
        subtractItemTextField.setOnAction(event->submitButton.fire());
        newGST.setOnAction(event -> gstList.add(Integer.parseInt(newGST.getText())));
        gstComboBox.setItems(gstList);
    }

    public void setProduct(Product selected) {
        this.product=selected;
        descTextField.setText(product.getDescription());
        sizeTextField.setText(product.getSize());
        int hsn = product.getHSN_Number();
        HSNTextField.setText(hsn == 0 ? "" : String.valueOf(hsn));
        gstComboBox.setValue(product.getGST());
        quantityTextField.setText(String.valueOf(product.getQuantity()));
        product_id = ProductJDBC.getProductIDByDescription(product.getDescription(), product.getSize());
    }

    public void submitProduct(ActionEvent event) throws IOException {
        String description = descTextField.getText();
        String size = sizeTextField.getText();
        String HSN_Number1 = HSNTextField.getText();
        String GST1 = String.valueOf(gstComboBox.getValue());
        String quantity1 = quantityTextField.getText();
        String addItem1 = addItemTextField.getText();
        String subItem1 = subtractItemTextField.getText();
        int addItem2 = 0;
        int subItem2 = 0;
        int HSN_Number2 = 0;
        int GST2 = 0;
        int quantity2 = 0;
        if(size.isEmpty()|| GST1.isEmpty() || quantity1.isEmpty() || addItem1.isEmpty() || subItem1.isEmpty()){
            textLabel.setText("Size, GST And Quantity Fields are Compulsory");
            return;
        }

        if(!HSNTextField.getText().isEmpty()){
            try{
                HSN_Number2 = Integer.parseInt(HSN_Number1);
            }catch (NumberFormatException e){
                textLabel.setText("Only Numbers Are Allowed in HSN/SAC Number");
                return;
            }
        }

        try{
            addItem2 = Integer.parseInt(addItem1);
            subItem2 = Integer.parseInt(subItem1);
            GST2 = Integer.parseInt(GST1);
            quantity2= Integer.parseInt(quantity1)+addItem2-subItem2;
        }catch(NumberFormatException e){
            textLabel.setText("Only Numbers are Allowed in GST and quantity");
            return;
        }
        if(quantity2<0){
            textLabel.setText("Can't Subtract More Than Available quantity");
            return;
        }
        ProductJDBC.updateProduct(product_id,description,size,HSN_Number2,GST2,quantity2);
        switchToProductDetails(event);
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

    public void switchToNewProduct(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("NewProduct.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
        stage.setTitle("New Product");
        stage.setScene(scene);
        stage.show();
    }

    public void switchToUpadteProduct(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("UpdateProduct.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
        stage.setTitle("Update Product");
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

    public void switchToDeleteProduct(ActionEvent event) throws IOException{
        root = FXMLLoader.load(getClass().getResource("DeleteProduct.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
        stage.setTitle("Delete Product");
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
