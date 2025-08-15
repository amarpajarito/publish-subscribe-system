package com.pajarito.pss;

import lombok.Data;

@Data
public class Message {
    String topic;
    String payload;
    String sender;

    public String getTopic() {

        return topic;
    }

    public String getPayload() {

        return payload;
    }

    public String getSender() {
        return sender;
    }
}
