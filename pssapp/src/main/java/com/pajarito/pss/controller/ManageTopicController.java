// src/main/java/com/pajarito/pss/controller/ManageTopicController.java
package com.pajarito.pss.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.Label;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.application.Platform;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

public class ManageTopicController {
    private int subscriberId;
    private String subscriberName;

    @FXML private ListView<String> topicList;
    @FXML private Label errorLabel;

    public void setSubscriber(int id, String name) {
        this.subscriberId = id;
        this.subscriberName = name;

        new Thread(() -> {
            try {
                URL url = new URL("http://localhost:8080/api/pss/topics");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String response = in.lines().collect(java.util.stream.Collectors.joining());
                in.close();

                ObjectMapper mapper = new ObjectMapper();
                List<String> topics = mapper.readValue(response, new TypeReference<List<String>>() {});
                Platform.runLater(() -> topicList.getItems().setAll(topics));
            } catch (Exception e) {
                Platform.runLater(() -> errorLabel.setText("Failed to load topics."));
            }
        }).start();
    }

    @FXML
    private void onSelectTopic() {
        String selected = topicList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            errorLabel.setText("Select a topic.");
            return;
        }
        errorLabel.setText("");
        new Thread(() -> {
            try {
                URL url = new URL("http://localhost:8080/api/pss/subscribe");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                String json = String.format("{\"name\":\"%s\",\"topic\":\"%s\"}", subscriberName, selected);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(json.getBytes());
                }

                int responseCode = conn.getResponseCode();
                Platform.runLater(() -> {
                    if (responseCode == 200) {
                        try {
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/pajarito/pss/chat-view.fxml"));
                            Parent root = loader.load();
                            ChatController chatController = loader.getController();
                            chatController.setSubscriberAndTopic(subscriberId, subscriberName, selected);
                            Stage stage = (Stage) topicList.getScene().getWindow();
                            Scene scene = new Scene(root, 400, 600);
                            stage.setScene(scene);
                            stage.setTitle("Messenger | Chat View");
                        } catch (Exception e) {
                            errorLabel.setText("Failed to load chat view.");
                        }
                    } else {
                        errorLabel.setText("Failed to subscribe to topic.");
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> errorLabel.setText("Error subscribing to topic."));
            }
        }).start();
    }

    @FXML
    private void onDeleteTopic() {
        String selected = topicList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            errorLabel.setText("Select a topic to delete.");
            return;
        }
        topicList.getItems().remove(selected);
        errorLabel.setText("");
    }

    @FXML
    private void onCreateTopic() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/pajarito/pss/create-topic-view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) topicList.getScene().getWindow();
            Scene scene = new Scene(root, 400, 600);
            stage.setScene(scene);
            stage.setTitle("Messenger | Create Topic");
            errorLabel.setText("");
        } catch (Exception e) {
            errorLabel.setText("Failed to load create topic view.");
        }
    }

    @FXML
    private void onCancelClick() {
        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/pajarito/pss/manage-subscriber-view.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) topicList.getScene().getWindow();
                Scene scene = new Scene(root, 400, 600);
                stage.setScene(scene);
                stage.setTitle("Messenger | Manage Subscribers");
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}