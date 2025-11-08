package com.tyrebilling.tyre_billing_system_m;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        Image applicationIcon = new Image(getClass().getResourceAsStream("watermark.png"));
        stage.getIcons().add(applicationIcon);
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 680, 1370);
        scene.getStylesheets().add(getClass().getResource("background.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
        stage.setTitle("AKHIL ENTERPRISES");
        stage.setScene(scene);
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        stage.setX(screenBounds.getMinX());
        stage.setY(screenBounds.getMinY());
        stage.setWidth(screenBounds.getWidth());
        stage.setHeight(screenBounds.getHeight());
        stage.setMaximized(true);
        stage.show();
    }
}
