package com.pajarito.pss.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;

import java.net.HttpURLConnection;
import java.net.URL;

public class DeleteSubscriberController {
    @FXML private Label subscriberNameLabel;
    @FXML private Label errorLabel;

    private int subscriberId;
    private String subscriberName;

    public void setSubscriber(int id, String name) {
        this.subscriberId = id;
        this.subscriberName = name;
        subscriberNameLabel.setText(name);
    }

    @FXML
    private void onDelete() {
        try {
            URL url = new URL("http://localhost:8080/api/pss/subscribers/" + subscriberId);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");
            int responseCode = conn.getResponseCode();
            if (responseCode == 200 || responseCode == 204) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/pajarito/pss/manage-subscriber-view.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) subscriberNameLabel.getScene().getWindow();
                Scene scene = new Scene(root, 400, 600);
                stage.setScene(scene);
                stage.setTitle("Messenger | Manage Subscribers");
            } else {
                errorLabel.setText("Failed to delete subscriber.");
            }
        } catch (Exception e) {
            errorLabel.setText("Error deleting subscriber.");
        }
    }

    @FXML
    private void onCancel() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/pajarito/pss/manage-subscriber-view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) subscriberNameLabel.getScene().getWindow();
            Scene scene = new Scene(root, 400, 600);
            stage.setScene(scene);
            stage.setTitle("Messenger | Manage Subscribers");
        } catch (Exception e) {
            errorLabel.setText("Error returning to manage view.");
        }
    }
}