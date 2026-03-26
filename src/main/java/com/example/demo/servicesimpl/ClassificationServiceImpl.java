package com.example.demo.servicesimpl;

import java.util.*;
import java.util.concurrent.ExecutorService;

import org.slf4j.*;
import org.springframework.stereotype.Service;

import com.example.demo.dto.ClassificationResponseDTO;
import com.example.demo.entity.*;

import com.example.demo.repository.*;
import com.example.demo.servicesinterface.ClassificationService;
import com.example.demo.util.TextUtil;

@Service
public class ClassificationServiceImpl implements ClassificationService {

    private static final Logger log = LoggerFactory.getLogger(ClassificationServiceImpl.class);

    private final TopicRepository topicRepo;
    private final ClassifiedTextRepository classifiedRepo;
    private final ExecutorService executor;

    public ClassificationServiceImpl(TopicRepository topicRepo,
                                     ClassifiedTextRepository classifiedRepo,
                                     ExecutorService executor) {
        this.topicRepo = topicRepo;
        this.classifiedRepo = classifiedRepo;
        this.executor = executor;
    }

    @Override
    public void processDocument(Long docId, String text) {

        List<Topic> topics = topicRepo.findAll();

        if (topics.isEmpty()) {
            log.warn("No topics found, skipping classification");
            return;
        }

        List<String> chunks = TextUtil.splitIntoSentences(text);

        chunks.forEach(chunk -> classify(chunk, docId, topics)); 
    }
    private void classify(String chunk, Long docId, List<Topic> topics) {

        if (chunk == null || chunk.isBlank()) return;

        String bestTopic = "UNCLASSIFIED";
        int maxScore = 0;

        for (Topic topic : topics) {
            int score = (int) topic.getKeywords().stream()
                    .filter(k -> chunk.toLowerCase().contains(k.toLowerCase()))
                    .count();

            if (score > maxScore) {
                maxScore = score;
                bestTopic = topic.getTitle();
            }
        }

        ClassifiedText ct = new ClassifiedText();
        ct.setDocumentId(docId);
        ct.setTextChunk(chunk);
        ct.setAssignedTopic(bestTopic);
        ct.setConfidence(maxScore);

        classifiedRepo.save(ct);
    }

    @Override
    public List<ClassificationResponseDTO> getResults(Long docId) {

        List<ClassifiedText> list = classifiedRepo.findByDocumentId(docId);

        return list.stream().map(e -> {
            ClassificationResponseDTO dto = new ClassificationResponseDTO();
            dto.setText(e.getTextChunk());
            dto.setTopic(e.getAssignedTopic());
            dto.setConfidence(e.getConfidence());
            return dto;
        }).toList();
    }
}