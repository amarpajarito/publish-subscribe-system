package com.pajarito.pss.serviceimpl;

import com.pajarito.pss.entity.TopicData;
import com.pajarito.pss.repository.TopicDataRepository;
import com.pajarito.pss.service.TopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TopicServiceImpl implements TopicService {

    @Autowired
    private TopicDataRepository topicDataRepository;

    @Override
    public void createTopic(String name) {
        TopicData topicData = new TopicData();
        topicData.setName(name);
        topicDataRepository.save(topicData);
    }

    @Override
    public List<String> getAllTopics() {
        List<String> topics = new ArrayList<>();
        topicDataRepository.findAll().forEach(topic -> topics.add(topic.getName()));
        return topics;
    }

    @Override
    public void deleteTopic(String name) {
        topicDataRepository.deleteAllByName(name);
    }
}