package com.pajarito.pss.model;

public class Message {
    private int id;
    private String payload;
    private String topic;
    private String subscriberName;

    public Message() {}

    public Message(int id, String payload, String topic, String subscriberName) {
        this.id = id;
        this.payload = payload;
        this.topic = topic;
        this.subscriberName = subscriberName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public String getTopic() {
        return topic;
    }
    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getSubscriberName() {
        return subscriberName;
    }
    public void setSubscriberName(String subscriberName) {
        this.subscriberName = subscriberName;
    }
}