package com.pajarito.pss.model;

import lombok.Data;

@Data
public class Topic {
    int id;
    String name;

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }
}