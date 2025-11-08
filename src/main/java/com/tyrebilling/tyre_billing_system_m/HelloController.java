package com.tyrebilling.tyre_billing_system_m;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;

public class HelloController {

    @FXML
    public Button buyerDetailsButton;
    public Button ProductDetailsButton;
    public Button Back;
    public Button BillingButton;
    public TextField invoiceField;
    public Button invoiceUpdateButton;
    @FXML
    private Stage stage;
    private Scene scene;
    private Parent root;



    @FXML
    public void switchToHelloNew(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("hello-view.fxml"));
        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
        stage.setTitle("AKHIL ENTERPRISES");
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

    public void updateInvoiceNumber(ActionEvent event) throws IOException, SQLException {
        if(invoiceField.getText().isEmpty()){
            Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
            alert1.setTitle("Missing Information");
            alert1.setHeaderText(null);
            alert1.setContentText("Provide Invoice Number To Update!");
            alert1.showAndWait();
            return;
        }

        String invoiceNumber = invoiceField.getText();
        int invoiceNumber1 = 0;

        try{
            invoiceNumber1 = Integer.parseInt(invoiceNumber);
        }catch (NumberFormatException e){
            Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
            alert1.setTitle("Incorrect Information");
            alert1.setHeaderText(null);
            alert1.setContentText("Provide Correct Invoice Number To Update!");
            alert1.showAndWait();
            return;
        }

        ProductJDBC.updateInvoiceNumber(invoiceNumber1);
        Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
        alert1.setTitle("Success");
        alert1.setHeaderText(null);
        alert1.setContentText("Invoice Number Updated Successfully!");
        alert1.showAndWait();
        return;
    }
}
