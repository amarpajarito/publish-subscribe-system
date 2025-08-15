package com.pajarito.pss.repository;

import com.pajarito.pss.entity.SubscriberData;
import org.springframework.data.repository.CrudRepository;

public interface SubscriberDataRepository extends CrudRepository<SubscriberData, Integer>{
    Iterable<SubscriberData> findSubscribersByTopic(String topic);
    SubscriberData findBySubscriberName(String subscriberName);
}
