// Java
package com.pajarito.pss.serviceimpl;

import com.pajarito.pss.entity.SubscriberData;
import com.pajarito.pss.model.Subscriber;
import com.pajarito.pss.repository.SubscriberDataRepository;
import com.pajarito.pss.service.SubscriberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class SubscriberServiceImpl implements SubscriberService {

    @Autowired
    SubscriberDataRepository subscriberDataRepository;

    @Override
    public void createSubscriber(String name) {
        SubscriberData subscriberData = new SubscriberData();
        subscriberData.setSubscriberName(name);
        subscriberDataRepository.save(subscriberData);
    }

    @Override
    public List<Subscriber> getAllSubscribers() {
        List<Subscriber> subscribers = new ArrayList<>();
        subscriberDataRepository.findAll().forEach(data -> {
            Subscriber subscriber = new Subscriber();
            subscriber.setId(data.getId());
            subscriber.setName(data.getSubscriberName());
            subscriber.setTopic(data.getTopic());
            subscribers.add(subscriber);
        });
        return subscribers;
    }

    @Override
    public void subscribe(String subscriberName, String topic) {
        SubscriberData subscriberData = subscriberDataRepository.findBySubscriberName(subscriberName);
        if (subscriberData != null) {
            subscriberData.setTopic(topic);
            subscriberDataRepository.save(subscriberData);
        }
    }

    @Override
    public Subscriber save(Subscriber subscriber) {
        SubscriberData subscriberData = new SubscriberData();
        subscriberData.setSubscriberName(subscriber.getName());
        subscriberData.setTopic(subscriber.getTopic());
        SubscriberData savedData = subscriberDataRepository.save(subscriberData);

        Subscriber savedSubscriber = new Subscriber();
        savedSubscriber.setId(savedData.getId());
        savedSubscriber.setName(savedData.getSubscriberName());
        savedSubscriber.setTopic(savedData.getTopic());
        return savedSubscriber;
    }

    @Override
    public void deleteSubscriber(int id) {
        subscriberDataRepository.deleteById(id);
    }

    @Override
    public List<String> getTopicsForSubscriber(String name) {
        SubscriberData subscriberData = subscriberDataRepository.findBySubscriberName(name);
        if (subscriberData != null && subscriberData.getTopic() != null) {
            return Collections.singletonList(subscriberData.getTopic());
        }
        return Collections.emptyList();
    }
}