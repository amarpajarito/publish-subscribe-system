package com.pajarito.pss.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.application.Platform;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Timer;
import java.util.TimerTask;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ChatController {

    @FXML
    private TextArea chatArea;
    @FXML
    private TextField messageField;
    @FXML
    private Label welcomeText;

    private int subscriberId;
    private String name;
    private String topic;
    private Timer refreshTimer;

    public void setSubscriberAndTopic(int subscriberId, String name, String topic) {
        this.subscriberId = subscriberId;
        this.name = name;
        this.topic = topic;
        updateWelcomeLabel();
        reloadMessages();
    }

    public void setSubscriber(int subscriberId, String name) {
        this.subscriberId = subscriberId;
        this.name = name;
        updateWelcomeLabel();
        reloadMessages();
    }

    public void setTopic(String topic) {
        this.topic = topic;
        updateWelcomeLabel();
        reloadMessages();
    }

    public String getTopic() {
        return topic;
    }

    private void updateWelcomeLabel() {
        StringBuilder label = new StringBuilder();
        if (topic != null && !topic.isEmpty()) {
            label.append("Topic: ").append(topic).append(" | ");
        }
        if (name != null && !name.isEmpty()) {
            label.append("Welcome, ").append(name).append("!");
        } else {
            label.append("Welcome!");
        }
        Platform.runLater(() -> welcomeText.setText(label.toString()));
    }

    private void reloadMessages() {
        if (name == null || name.isEmpty() || topic == null || topic.isEmpty()) {
            Platform.runLater(() -> chatArea.clear());
            stopAutoRefresh();
            return;
        }
        loadMessages();
        startAutoRefresh();
    }

    private void startAutoRefresh() {
        stopAutoRefresh();
        refreshTimer = new Timer(true);
        refreshTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                loadMessages();
            }
        }, 1000, 1000);
    }

    private void stopAutoRefresh() {
        if (refreshTimer != null) {
            refreshTimer.cancel();
            refreshTimer = null;
        }
    }

    private void loadMessages() {
        if (name == null || name.isEmpty() || topic == null || topic.isEmpty()) {
            return;
        }
        new Thread(() -> {
            try {
                URL url = new URL("http://localhost:8080/api/pss/messages/" + name + "/" + topic);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();

                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(response.toString());
                StringBuilder messages = new StringBuilder();
                for (JsonNode node : root) {
                    String payload = node.has("payload") ? node.get("payload").asText() : "";
                    String sender = node.has("subscriberName") ? node.get("subscriberName").asText() : "";
                    messages.append(sender).append(": ").append(payload).append("\n");
                }
                Platform.runLater(() -> chatArea.setText(messages.toString()));
            } catch (Exception e) {
                Platform.runLater(() -> chatArea.setText("Failed to load messages."));
            }
        }).start();
    }

    @FXML
    private void onSendButtonClick() {
        String message = messageField.getText().trim();
        if (!message.isEmpty() && name != null && !name.isEmpty() && topic != null && !topic.isEmpty()) {
            new Thread(() -> {
                try {
                    URL url = new URL("http://localhost:8080/api/pss/publish");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json");
                    conn.setDoOutput(true);

                    String json = String.format("{\"payload\":\"%s\",\"topic\":\"%s\",\"subscriberName\":\"%s\"}", message, topic, name);
                    try (OutputStream os = conn.getOutputStream()) {
                        os.write(json.getBytes());
                        os.flush();
                    }

                    int responseCode = conn.getResponseCode();
                    if (responseCode == 200) {
                        Platform.runLater(() -> messageField.clear());
                        loadMessages();
                    } else {
                        Platform.runLater(() -> chatArea.appendText("\nFailed to send message."));
                    }
                } catch (Exception e) {
                    Platform.runLater(() -> chatArea.appendText("\nFailed to send message."));
                }
            }).start();
        }
    }

    @FXML
    private void onRefreshClick() {
        loadMessages();
    }

    @FXML
    private void onCancelClick() {
        stopAutoRefresh();
        Platform.runLater(() -> {
            try {
                javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/pajarito/pss/manage-topic-view.fxml"));
                javafx.scene.Parent root = loader.load();
                com.pajarito.pss.controller.ManageTopicController controller = loader.getController();
                controller.setSubscriber(subscriberId, name);
                javafx.stage.Stage stage = (javafx.stage.Stage) chatArea.getScene().getWindow();
                javafx.scene.Scene scene = new javafx.scene.Scene(root, 400, 600);
                stage.setScene(scene);
                stage.setTitle("Messenger | Manage Topics");
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @FXML
    public void initialize() {
        stopAutoRefresh();
    }
}