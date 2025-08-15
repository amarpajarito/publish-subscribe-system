package com.pajarito.pss.controller;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ManagePublishSubscribeJFXApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ManagePublishSubscribeJFXApp.class.getResource("/com/pajarito/pss/splash-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 400, 600);
        stage.setScene(scene);
        stage.setTitle("Messenger");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}