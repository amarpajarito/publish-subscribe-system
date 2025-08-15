package com.pajarito.pss.serviceimpl;

import com.pajarito.pss.entity.MessageData;
import com.pajarito.pss.model.Message;
import com.pajarito.pss.repository.MessageDataRepository;
import com.pajarito.pss.service.MessageService;
import com.pajarito.pss.service.TopicService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MessageServiceImpl implements MessageService {
    Logger logger = LoggerFactory.getLogger(MessageServiceImpl.class);

    @Autowired
    private MessageDataRepository messageDataRepository;

    @Autowired
    private TopicService topicService;

    @Override
    public void createTopic(String topic) {
        topicService.createTopic(topic);
    }

    @Override
    public List<String> getAllTopics() {
        return topicService.getAllTopics();
    }

    @Override
    public void publish(Message message) {
        MessageData messageData = new MessageData();
        messageData.setTopic(message.getTopic());
        messageData.setPayload(message.getPayload());
        messageData.setSubscriberName(message.getSubscriberName());
        messageDataRepository.save(messageData);
    }

    @Override
    public List<Message> getMessages(String subscriberName) {
        return Collections.emptyList();
    }

    @Override
    public List<Message> getMessagesByTopic(String subscriberName, String topic) {
        List<Message> messages = new ArrayList<>();
        messageDataRepository.findAllByTopic(topic)
                .forEach(msgData -> {
                    Message message = new Message();
                    message.setTopic(msgData.getTopic());
                    message.setId(msgData.getId());
                    message.setSubscriberName(msgData.getSubscriberName());
                    message.setPayload(msgData.getPayload());
                    messages.add(message);
                });
        return messages;
    }
}