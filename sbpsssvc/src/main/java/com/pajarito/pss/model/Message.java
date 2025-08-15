package com.pajarito.pss.model;

import lombok.Data;

@Data
public class Message{
    int id;
    String payload;
    String topic;
    String subscriberName;

    public String getTopic() {
        return topic;
    }

    public String getPayload() {
        return payload;
    }

    public String getSubscriberName() {
        return subscriberName;
    }

}
