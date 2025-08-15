package com.pajarito.pss.controller;

import com.pajarito.pss.model.Subscriber;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.Label;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

public class ManageSubscriberController {
    @FXML private ListView<String> subscriberList;
    @FXML private Label errorLabel;

    private List<Subscriber> subscribers;

    @FXML
    public void initialize() {
        new Thread(() -> {
            try {
                URL url = new URL("http://localhost:8080/api/pss/subscribers");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String response = in.lines().collect(java.util.stream.Collectors.joining());
                in.close();

                ObjectMapper mapper = new ObjectMapper();
                subscribers = mapper.readValue(response, new TypeReference<List<Subscriber>>() {});
                List<String> names = subscribers.stream()
                        .map(Subscriber::getName)
                        .collect(java.util.stream.Collectors.toList());

                Platform.runLater(() -> subscriberList.getItems().setAll(names));
            } catch (Exception e) {
                Platform.runLater(() -> errorLabel.setText("Failed to load subscribers."));
            }
        }).start();
    }

    @FXML
    private void onSelectSubscriber() {
        String selected = subscriberList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            errorLabel.setText("Select a subscriber.");
            return;
        }
        errorLabel.setText("");
        try {
            Subscriber subscriber = subscribers.stream()
                    .filter(s -> s.getName().equals(selected))
                    .findFirst()
                    .orElse(null);
            if (subscriber == null) {
                errorLabel.setText("Subscriber not found.");
                return;
            }
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/pajarito/pss/manage-topic-view.fxml"));
            Parent root = loader.load();
            ManageTopicController topicController = loader.getController();
            topicController.setSubscriber(subscriber.getId(), subscriber.getName());
            Stage stage = (Stage) subscriberList.getScene().getWindow();
            Scene scene = new Scene(root, 400, 600);
            stage.setScene(scene);
            stage.setTitle("Messenger | Manage Topics");
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Failed to load topic manager.");
        }
    }

    @FXML
    private void onAddSubscriber() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/pajarito/pss/create-subscriber-view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) subscriberList.getScene().getWindow();
            Scene scene = new Scene(root, 400, 600);
            stage.setScene(scene);
            stage.setTitle("Messenger | Create Subscribers");
        } catch (Exception e) {
            errorLabel.setText("Failed to load create subscriber view.");
        }
    }

    @FXML
    private void onDeleteSubscriber() {
        String selected = subscriberList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            errorLabel.setText("Select a subscriber to delete.");
            return;
        }
        errorLabel.setText("");
        try {
            Subscriber subscriber = subscribers.stream()
                    .filter(s -> s.getName().equals(selected))
                    .findFirst()
                    .orElse(null);
            if (subscriber == null) {
                errorLabel.setText("Subscriber not found.");
                return;
            }
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/pajarito/pss/delete-subscriber-view.fxml"));
            Parent root = loader.load();
            DeleteSubscriberController deleteController = loader.getController();
            deleteController.setSubscriber(subscriber.getId(), subscriber.getName());
            Stage stage = (Stage) subscriberList.getScene().getWindow();
            Scene scene = new Scene(root, 400, 600);
            stage.setScene(scene);
            stage.setTitle("Messenger | Delete Subscribers");
        } catch (Exception e) {
            errorLabel.setText("Failed to load delete subscriber prompt.");
        }
    }

    @FXML
    private void onCancelClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/pajarito/pss/splash-view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) subscriberList.getScene().getWindow();
            Scene scene = new Scene(root, 400, 600);
            stage.setScene(scene);
            stage.setTitle("Messenger");
        } catch (Exception e) {
            errorLabel.setText("Failed to return to splash screen.");
        }
    }
}