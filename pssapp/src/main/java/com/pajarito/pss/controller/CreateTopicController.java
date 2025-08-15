// src/main/java/com/pajarito/pss/controller/CreateTopicController.java
package com.pajarito.pss.controller;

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

public class CreateTopicController {

    private int subscriberId;
    private String name;

    @FXML
    private TextField topicField;
    @FXML
    private Label errorLabel;

    public void setSubscriber(int id, String name) {
        this.subscriberId = id;
        this.name = name;
    }

    @FXML
    private void onContinueClick() {
        String topic = topicField.getText().trim();
        if (topic.isEmpty()) {
            errorLabel.setText("Topic cannot be empty.");
            return;
        }
        errorLabel.setText("");
        new Thread(() -> {
            try {
                URL createTopicUrl = new URL("http://localhost:8080/api/pss/topic?topic=" + topic);
                HttpURLConnection createConn = (HttpURLConnection) createTopicUrl.openConnection();
                createConn.setRequestMethod("POST");
                createConn.getResponseCode();

                URL subscribeUrl = new URL("http://localhost:8080/api/pss/subscribe");
                HttpURLConnection subscribeConn = (HttpURLConnection) subscribeUrl.openConnection();
                subscribeConn.setRequestMethod("POST");
                subscribeConn.setRequestProperty("Content-Type", "application/json");
                subscribeConn.setDoOutput(true);
                String json = String.format("{\"name\":\"%s\",\"topic\":\"%s\"}", name, topic);
                try (OutputStream os = subscribeConn.getOutputStream()) {
                    os.write(json.getBytes());
                }
                int subscribeResponse = subscribeConn.getResponseCode();

                Platform.runLater(() -> {
                    if (subscribeResponse == 200) {
                        try {
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/pajarito/pss/manage-topic-view.fxml"));
                            Parent root = loader.load();
                            ManageTopicController manageTopicController = loader.getController();
                            manageTopicController.setSubscriber(subscriberId, name);
                            Stage stage = (Stage) topicField.getScene().getWindow();
                            Scene scene = new Scene(root, 400, 600);
                            stage.setScene(scene);
                        } catch (Exception e) {
                            e.printStackTrace();
                            errorLabel.setText("Failed to load topic manager: " + e.getMessage());
                        }
                    } else {
                        errorLabel.setText("Failed to subscribe to topic.");
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> errorLabel.setText("Error creating topic or subscribing."));
            }
        }).start();
    }
}