package com.example.demo.controller;

import org.slf4j.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.TopicRequestDTO;
import com.example.demo.entity.Topic;
import com.example.demo.exception.CustomException;
import com.example.demo.mapper.TopicMapper;
import com.example.demo.repository.TopicRepository;

import java.util.List;

@RestController
@RequestMapping("/api/topics")
public class TopicController {

    private static final Logger log = LoggerFactory.getLogger(TopicController.class);

    private final TopicRepository repo;
    private final TopicMapper mapper;

    public TopicController(TopicRepository repo, TopicMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    // ✅ CREATE
    @PostMapping
    public ResponseEntity<?> create(@RequestBody TopicRequestDTO dto) {

        try {
            log.info("Creating topic");

            if (dto.getTitle() == null || dto.getTitle().isBlank()) {
                throw new CustomException("Title cannot be empty");
            }

            Topic topic = mapper.toEntity(dto);

            return ResponseEntity.ok(repo.save(topic));

        } catch (CustomException e) {
            log.error("Validation error", e);
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (Exception e) {
            log.error("Error creating topic", e);
            return ResponseEntity.status(500).body("Internal Error");
        }
    }

    // ✅ READ ALL
    @GetMapping
    public ResponseEntity<?> getAll() {

        try {
            log.info("Fetching all topics");
            List<Topic> list = repo.findAll();
            return ResponseEntity.ok(list);

        } catch (Exception e) {
            log.error("Error fetching topics", e);
            return ResponseEntity.status(500).body("Error");
        }
    }

    // ✅ READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {

        try {
            log.info("Fetching topic id={}", id);

            Topic topic = repo.findById(id)
                    .orElseThrow(() -> new CustomException("Topic not found"));

            return ResponseEntity.ok(topic);

        } catch (CustomException e) {
            log.error("Not found", e);
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (Exception e) {
            log.error("Error", e);
            return ResponseEntity.status(500).body("Error");
        }
    }

    // ✅ UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                   @RequestBody TopicRequestDTO dto) {

        try {
            log.info("Updating topic id={}", id);

            Topic existing = repo.findById(id)
                    .orElseThrow(() -> new CustomException("Topic not found"));

            existing.setTitle(dto.getTitle());
            existing.setKeywords(dto.getKeywords());

            return ResponseEntity.ok(repo.save(existing));

        } catch (CustomException e) {
            log.error("Validation error", e);
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (Exception e) {
            log.error("Error updating", e);
            return ResponseEntity.status(500).body("Internal Error");
        }
    }

    // ✅ DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {

        try {
            log.info("Deleting topic id={}", id);

            Topic topic = repo.findById(id)
                    .orElseThrow(() -> new CustomException("Topic not found"));

            repo.delete(topic);

            return ResponseEntity.ok("Deleted successfully");

        } catch (CustomException e) {
            log.error("Not found", e);
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (Exception e) {
            log.error("Error deleting", e);
            return ResponseEntity.status(500).body("Internal Error");
        }
    }
}