package com.pajarito.pss.service;

import com.pajarito.pss.model.Subscriber;
import java.util.List;

public interface SubscriberService {
    void createSubscriber(String name);
    List<Subscriber> getAllSubscribers();
    void subscribe(String name, String topic);
    Subscriber save(Subscriber subscriber);
    void deleteSubscriber(int id);
    List<String> getTopicsForSubscriber(String name);
}