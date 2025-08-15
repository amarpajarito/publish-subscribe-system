package com.pajarito.pss.model;

import lombok.Data;

@   Data
public class Subscriber {
    int id;
    String topic;
    String name;

    public String getTopic() {
        return topic;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }
}
