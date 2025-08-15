package com.pajarito.pss.controller;

import com.pajarito.pss.model.Subscriber;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.application.Platform;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import com.fasterxml.jackson.databind.ObjectMapper;

public class CreateSubscriberController {

    @FXML
    private TextField nameField;
    @FXML
    private Label errorLabel;

    @FXML
    private void onContinueClick() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            errorLabel.setText("Name cannot be empty.");
            return;
        }
        errorLabel.setText("");
        new Thread(() -> {
            try {
                URL url = new URL("http://localhost:8080/api/pss/subscribers");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                ObjectMapper mapper = new ObjectMapper();
                Subscriber subscriber = new Subscriber();
                subscriber.setId(0);
                subscriber.setName(name);
                subscriber.setTopic(null);
                String json = mapper.writeValueAsString(subscriber);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(json.getBytes());
                }

                if (conn.getResponseCode() != 200 && conn.getResponseCode() != 201) {
                    Platform.runLater(() -> errorLabel.setText("Failed to create subscriber."));
                    return;
                }

                Subscriber created = mapper.readValue(conn.getInputStream(), Subscriber.class);

                Platform.runLater(() -> {
                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/pajarito/pss/manage-subscriber-view.fxml"));
                        Parent root = loader.load();
                        ManageSubscriberController manageController = loader.getController();
                        Stage stage = (Stage) nameField.getScene().getWindow();
                        Scene scene = new Scene(root, 400, 600);
                        stage.setScene(scene);
                        stage.setTitle("Messenger | Manage Subscribers");
                    } catch (Exception e) {
                        errorLabel.setText("Failed to load subscriber manager.");
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> errorLabel.setText("Failed to create subscriber."));
            }
        }).start();
    }
}