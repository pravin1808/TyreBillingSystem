package com.tyrebilling.tyre_billing_system_m;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.*;
import java.util.Optional;
import java.util.ResourceBundle;

import java.io.IOException;

public class BuyerDetailsController implements Initializable {
    public Button Back;
    public Button newUserButton;
    public Button buyerDetailsButton;
    public Button deleteBuyerButton;
    public Button ProductDetailsButton;
    public Button updateUserButton;
    public Button BillingButton;
    public TextField filterByShop;
    public TextField filterByNumber;
    public Label showText;
    public Button billingButton;
    public Label billText;

    @FXML
    private TableView<Buyer> buyers;

    @FXML
    private TableColumn<Buyer, String> buyerName;
    @FXML
    private TableColumn<Buyer, Long> mobileNumber;
    @FXML
    private TableColumn<Buyer, String> address;
    @FXML
    private TableColumn<Buyer, String> gstin;
    @FXML
    private TableColumn<Buyer, String> stateName;
    @FXML
    private TableColumn<Buyer, String> code;

    private Stage stage;
    private Scene scene;
    private Parent root;

    ObservableList<Buyer> masterList;


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        buyerName.setCellValueFactory(new PropertyValueFactory<Buyer, String>("buyerName"));
        mobileNumber.setCellValueFactory(new PropertyValueFactory<Buyer, Long>("mobileNumber"));
        address.setCellValueFactory(cellData -> {
            String address = cellData.getValue().getAddress();
            if (address == null || address.trim().isEmpty()) {
                return new ReadOnlyStringWrapper("-");
            }
            return new ReadOnlyStringWrapper(address);
        });
        gstin.setCellValueFactory(cellData -> {
            String gstin = cellData.getValue().getGstin();
            if (gstin == null || gstin.trim().isEmpty()) {
                return new ReadOnlyStringWrapper("-");
            } else {
                return new ReadOnlyStringWrapper(gstin);
            }
        });
        stateName.setCellValueFactory(cellData -> {
            String state = cellData.getValue().getStateName();
            if (state == null || state.trim().isEmpty()) {
                return new ReadOnlyStringWrapper("-");
            }
            return new ReadOnlyStringWrapper(state);
        });
        code.setCellValueFactory(cellData -> {
            int code = cellData.getValue().getCode();  // getter for code field returning int
            String displayValue = (code == 0) ? "-" : String.valueOf(code);
            return new ReadOnlyStringWrapper(displayValue);
        });
        masterList = FXCollections.observableList(BuyerJDBC.loadData());

        FilteredList<Buyer> filteredList = new FilteredList<>(masterList, b -> true);

        buyers.setItems(filteredList);

        filterByShop.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredList.setPredicate(buyer -> {
                if (newValue == null || newValue.isBlank()) {
                    return true; // show all if search is empty
                }

                String filter = newValue.toLowerCase();
                return buyer.getBuyerName().toLowerCase().contains(filter);
            });
        });

        filterByNumber.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredList.setPredicate(buyer -> {
                if(newValue == null || newValue.isBlank()){
                    return true;
                }
                String filter = newValue.toLowerCase();
                return buyer.getMobileNumber().toString().contains(filter);
            });
        });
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

    public void switchToUpdateBuyer(ActionEvent event) throws IOException{
        Buyer selected = buyers.getSelectionModel().getSelectedItem();
        if(selected == null){
            showText.setText("Select a Buyer First");
        }else {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("UpdateBuyer.fxml"));
            Parent root = loader.load();
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // Get controller for the second FXML
            UpdateBuyerController controller = loader.getController();

            // Pass the selected Buyer to the second controller
            controller.setBuyer(selected);
            scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
            stage.setTitle("Update Buyer");
            stage.setScene(scene);
            stage.show();
        }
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

    public void switchToDeleteBuyer(ActionEvent event) throws IOException{
        Buyer selected = buyers.getSelectionModel().getSelectedItem();
        if(selected == null){
            showText.setText("Select a Buyer First To Delete");
            return;
        }else{
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Delete");
            alert.setHeaderText("Delete Buyer?");
            alert.setContentText("Are You Sure To Delete The Buyer?");

            DialogPane dialogPane = alert.getDialogPane();
            dialogPane.getStyleClass().add("my-alert");
            dialogPane.getStylesheets().add(getClass().getResource("alert-styles.css").toExternalForm());
            Optional<ButtonType> result = alert.showAndWait();
            if(result.isPresent() && result.get() == ButtonType.OK){
                BuyerJDBC.deleteBuyerByID(selected.getBuyer_id());
                Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
                alert1.setTitle("Success");
                alert1.setHeaderText(null);
                alert1.setContentText("Buyer Deleted Successfully");
                alert1.showAndWait();
            }


        }
        switchToBuyerDetails(event);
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
        Buyer selected = buyers.getSelectionModel().getSelectedItem();
        if(selected == null){
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Select a Buyer");
            alert.setHeaderText(null);
            alert.setContentText("Select a Buyer For Billing");
            alert.showAndWait();
            return;
        }else{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("BillingProducts.fxml"));
            Parent root = loader.load();
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // Get controller for the second FXML
            BillingProductsController controller = loader.getController();

            // Pass the selected Buyer to the second controller
            controller.billProduct(selected);
            scene = new Scene(root);
            stage.setTitle("Billing Products");
            stage.setScene(scene);
        }
    }


    public void switchToBilling2(ActionEvent event) throws IOException {
        root = FXMLLoader.load(getClass().getResource("BillingProducts.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setTitle("Billing Products");
        stage.setScene(scene);
        stage.show();
    }
}

