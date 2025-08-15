package com.pajarito.pss.service;

import com.pajarito.pss.model.Message;
import java.util.List;

public interface MessageService {
    void createTopic(String topic);
    List<String> getAllTopics();
    void publish(Message message);
    List<Message> getMessages(String subscriberName);
    List<Message> getMessagesByTopic(String subscriberName, String topic);
}