package com.tyrebilling.tyre_billing_system_m;

import javafx.beans.property.Property;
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
import javafx.stage.Stage;
import javafx.fxml.Initializable;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;

public class ProductDetailsController implements Initializable {
    public Button Back;

    public Button buyerDetailsButton;
    public Button newProductButton;
    public Button UpdateProductButton;
    public Button ProductDetailsButton;
    public Button DeleteProductButton;
    public Button BillingButton;
    public Label textLabel;
    public TextField textField;
    public TextField searchBySize;

    @FXML
    private Stage stage;
    private Scene scene;
    private Parent root;

    @FXML
    private TableView<Product> productTableView;
    @FXML
    private TableColumn<Product, String> descColumn;
    @FXML
    private TableColumn<Product, String> size;
    @FXML
    private TableColumn<Product, String> HSNColumn;
    @FXML
    private TableColumn<Product, Integer> GSTColumn;
    @FXML
    private TableColumn<Product, Integer> quantityColumn;


    public Product product;

    ObservableList<Product> masterList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        descColumn.setCellValueFactory(cellData -> {
            String desc = cellData.getValue().getDescription();
            if (desc == null || desc.trim().isEmpty()) {
                return new ReadOnlyStringWrapper("-");
            }
            return new ReadOnlyStringWrapper(desc);
        });
        size.setCellValueFactory(new PropertyValueFactory<Product, String>("size"));
        HSNColumn.setCellValueFactory(cellData -> {
            int hsn = cellData.getValue().getHSN_Number();
            String displayValue = (hsn == 0) ? "-" : String.valueOf(hsn);
            return new ReadOnlyStringWrapper(displayValue);
        });
        GSTColumn.setCellValueFactory(new PropertyValueFactory<Product, Integer>("GST"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<Product, Integer>("quantity"));
        try {
            masterList = FXCollections.observableList(ProductJDBC.loadData());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        FilteredList<Product> filteredList = new FilteredList<>(masterList, b -> true);
        productTableView.setItems(filteredList);
        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredList.setPredicate(product -> {
                if (newValue == null || newValue.isBlank()) {
                    return true; // show all if search is empty
                }

                String filter = newValue.toLowerCase();
                return product.getDescription().toLowerCase().contains(filter);
            });
        });

        searchBySize.textProperty().addListener((observable,oldValue,newValue) -> {
            filteredList.setPredicate(product -> {
                if (newValue == null || newValue.isBlank()){
                    return true;
                }

                String filter = newValue.toLowerCase();
                return product.getSize().toLowerCase().contains(filter);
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
        Product selected = productTableView.getSelectionModel().getSelectedItem();
        if(selected == null){
            textLabel.setText("First Select a Product To Update");
        }else{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("UpdateProduct.fxml"));
            Parent root = loader.load();
            stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            UpdateProductController controller = loader.getController();
            controller.setProduct(selected);
            scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
            stage.setTitle("Update Product");
            stage.setScene(scene);
            stage.show();
        }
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
        Product selected = productTableView.getSelectionModel().getSelectedItem();
        if(selected == null){
            textLabel.setText("First Select a Product To Delete");
            return;
        }else{
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Delete");
            alert.setHeaderText("Delete Product?");
            alert.setContentText("Are You Sure To Delete The Product?");
            Optional<ButtonType> result = alert.showAndWait();
            if(result.isPresent() && result.get() == ButtonType.OK){
                ProductJDBC.deleteProductByProductID(selected.getProduct_id());
                Alert alert1 = new Alert(Alert.AlertType.INFORMATION);
                alert1.setTitle("Success");
                alert1.setHeaderText(null);
                alert1.setContentText("Product Deleted Successfully");
                alert1.showAndWait();
            }
        }
        switchToProductDetails(event);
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

