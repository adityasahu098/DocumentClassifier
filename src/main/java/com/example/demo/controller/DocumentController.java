package com.example.demo.controller;

import org.slf4j.*;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.DocumentRequestDTO;
import com.example.demo.entity.Document;
import com.example.demo.exception.CustomException;
import com.example.demo.repository.DocumentRepository;
import com.example.demo.servicesinterface.ClassificationService;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private static final Logger log = LoggerFactory.getLogger(DocumentController.class);

    private final DocumentRepository docRepo;
    private final ClassificationService service;

    public DocumentController(DocumentRepository docRepo,
                              ClassificationService service) {
        this.docRepo = docRepo;
        this.service = service;
    }

    // ✅ CREATE
    @PostMapping
    public ResponseEntity<?> create(@RequestBody DocumentRequestDTO req) {

        try {
            log.info("Creating document");

            if (req.getText() == null || req.getText().isBlank()) {
                throw new CustomException("Text cannot be empty");
            }

            Document doc = new Document();
            doc.setOriginalText(req.getText());

            doc = docRepo.save(doc);

            service.processDocument(doc.getId(), req.getText());

            return ResponseEntity.ok(doc);

        } catch (CustomException e) {
            log.error("Validation error", e);
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (Exception e) {
            log.error("Error creating document", e);
            return ResponseEntity.status(500).body("Internal Error");
        }
    }

    // ✅ READ ALL (without pagination)
    @GetMapping
    public ResponseEntity<?> getAll() {

        try {
            log.info("Fetching all documents");
            List<Document> list = docRepo.findAll();
            return ResponseEntity.ok(list);

        } catch (Exception e) {
            log.error("Error fetching all", e);
            return ResponseEntity.status(500).body("Error");
        }
    }

    // ✅ READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {

        try {
            log.info("Fetching document id={}", id);

            Document doc = docRepo.findById(id)
                    .orElseThrow(() -> new CustomException("Document not found"));

            return ResponseEntity.ok(doc);

        } catch (CustomException e) {
            log.error("Not found", e);
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (Exception e) {
            log.error("Error fetching by id", e);
            return ResponseEntity.status(500).body("Error");
        }
    }

    // ✅ UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @RequestBody DocumentRequestDTO req) {

        try {
            log.info("Updating document id={}", id);

            Document existing = docRepo.findById(id)
                    .orElseThrow(() -> new CustomException("Document not found"));

            existing.setOriginalText(req.getText());

            existing = docRepo.save(existing);

            return ResponseEntity.ok(existing);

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
            log.info("Deleting document id={}", id);

            Document doc = docRepo.findById(id)
                    .orElseThrow(() -> new CustomException("Document not found"));

            docRepo.delete(doc);

            return ResponseEntity.ok("Deleted successfully");

        } catch (CustomException e) {
            log.error("Not found", e);
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (Exception e) {
            log.error("Error deleting", e);
            return ResponseEntity.status(500).body("Internal Error");
        }
    }

    // ✅ PAGINATION
    @GetMapping("/paginated")
    public ResponseEntity<?> getPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        try {
            log.info("Fetching paginated data page={} size={}", page, size);

            Pageable pageable = PageRequest.of(page, size);
            Page<Document> docs = docRepo.findAll(pageable);

            return ResponseEntity.ok(docs);

        } catch (Exception e) {
            log.error("Pagination error", e);
            return ResponseEntity.status(500).body("Error");
        }
    }

    // ✅ CLASSIFICATION RESULT
    @GetMapping("/{id}/results")
    public ResponseEntity<?> getResults(@PathVariable Long id) {

        try {
            log.info("Fetching classification results for id={}", id);
            return ResponseEntity.ok(service.getResults(id));

        } catch (Exception e) {
            log.error("Error fetching results", e);
            return ResponseEntity.status(500).body("Error");
        }
    }
}