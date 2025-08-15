package com.pajarito.pss.controller;

import com.pajarito.pss.model.Message;
import com.pajarito.pss.model.Subscriber;
import com.pajarito.pss.service.MessageService;
import com.pajarito.pss.service.SubscriberService;
import com.pajarito.pss.service.TopicService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/pss")
public class PssController {

    Logger logger = LoggerFactory.getLogger(PssController.class);

    @Autowired
    private MessageService messageService;

    @Autowired
    private SubscriberService subscriberService;

    @Autowired
    private TopicService topicService;

    @PostMapping("/topic")
    public ResponseEntity<String> createTopic(@RequestParam String topic) {
        try {
            topicService.createTopic(topic);
            logger.info("Topic created: {}", topic);
            return ResponseEntity.ok("Topic created: " + topic);
        } catch (Exception ex) {
            logger.error("Failed to create topic: {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
        }
    }

    @GetMapping("/topics")
    public ResponseEntity<List<String>> getAllTopics() {
        try {
            List<String> topics = topicService.getAllTopics();
            logger.info("Topics retrieved: {}", topics.size());
            return ResponseEntity.ok(topics);
        } catch (Exception ex) {
            logger.error("Failed to get topics: {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/subscribers")
    public ResponseEntity<Subscriber> createSubscriber(@RequestBody Subscriber subscriber) {
        try {
            Subscriber saved = subscriberService.save(subscriber);
            logger.info("Subscriber created: {}", saved.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception ex) {
            logger.error("Failed to create subscriber: {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/subscribers")
    public ResponseEntity<List<Subscriber>> getAllSubscribers() {
        try {
            List<Subscriber> subscribers = subscriberService.getAllSubscribers();
            logger.info("Subscribers retrieved: {}", subscribers.size());
            return ResponseEntity.ok(subscribers);
        } catch (Exception ex) {
            logger.error("Failed to get subscribers: {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/subscribers/{id}")
    public ResponseEntity<Void> deleteSubscriber(@PathVariable int id) {
        try {
            subscriberService.deleteSubscriber(id);
            logger.info("Subscriber deleted: {}", id);
            return ResponseEntity.noContent().build();
        } catch (Exception ex) {
            logger.error("Failed to delete subscriber: {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/subscribe")
    public ResponseEntity<String> subscribe(@RequestBody Subscriber subscriber) {
        logger.info("subscribe Input >> {}", subscriber);
        try {
            subscriberService.subscribe(subscriber.getName(), subscriber.getTopic()); // returns void
            return ResponseEntity.ok("Subscribed to topic: " + subscriber.getTopic());
        } catch (Exception ex) {
            logger.error("Failed to subscribe: {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
        }
    }

    @PostMapping("/publish")
    public ResponseEntity<String> publish(@RequestBody Message message) {
        logger.info("publish Input >> {}", message);
        try {
            messageService.publish(message);
            return ResponseEntity.ok("Message published to topic: " + message.getTopic());
        } catch (Exception ex) {
            logger.error("Failed to publish message: {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
        }
    }

    @GetMapping("/messages/{subscriber}")
    public ResponseEntity<List<Message>> getMessages(@PathVariable String subscriber) {
        logger.info("Input subscriber name >> {}", subscriber);
        try {
            List<Message> messages = messageService.getMessages(subscriber);
            return ResponseEntity.ok(messages);
        } catch (Exception ex) {
            logger.error("Failed to get messages: {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/messages/{subscriber}/{topic}")
    public ResponseEntity<List<Message>> getMessagesByTopic(@PathVariable String subscriber, @PathVariable String topic) {
        logger.info("Input subscriber name >> {}, topic >> {}", subscriber, topic);
        try {
            List<Message> messages = messageService.getMessagesByTopic(subscriber, topic);
            return ResponseEntity.ok(messages);
        } catch (Exception ex) {
            logger.error("Failed to get messages: {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}