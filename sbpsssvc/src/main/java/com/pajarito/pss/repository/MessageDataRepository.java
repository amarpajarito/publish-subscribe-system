package com.pajarito.pss.repository;

import com.pajarito.pss.entity.MessageData;
import org.springframework.data.repository.CrudRepository;

public interface MessageDataRepository extends CrudRepository<MessageData,Integer> {
    Iterable<MessageData> findAllBySubscriberName(String subscriberName);
    Iterable<MessageData> findAllBySubscriberNameAndTopic(String subscriberName, String topic);
    void deleteAllBySubscriberName(String subscriberName);
    Iterable<MessageData> findAllByTopic(String topic);
}