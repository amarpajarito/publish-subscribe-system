package com.pajarito.pss.service;

import java.util.List;

public interface TopicService {
    void createTopic(String name);
    List<String> getAllTopics();
    void deleteTopic(String name);
}