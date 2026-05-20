package com.example.yemekplani;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/yemekplani/hello-view2.fxml"));
        Parent root = fxmlLoader.load();

        Scene scene = new Scene(root, 1100, 640); // genişlik 1100, yükseklik 640

        stage.setTitle("Yemek Planlama");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}

