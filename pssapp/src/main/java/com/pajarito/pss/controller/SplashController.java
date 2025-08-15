package com.pajarito.pss.controller;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

public class SplashController {
    @FXML
    private void onProceedClick(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/pajarito/pss/manage-subscriber-view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root, 400, 600);
            stage.setScene(scene);
            stage.setTitle("Messenger | Manage Subscribers");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}