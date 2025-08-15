package com.pajarito.pss.repository;

import com.pajarito.pss.entity.TopicData;
import org.springframework.data.repository.CrudRepository;

public interface TopicDataRepository extends CrudRepository<TopicData, Integer> {
    Iterable<TopicData> findAllByName(String name);
    void deleteAllByName(String name);
}