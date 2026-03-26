package com.example.demo.servicesinterface;

import java.util.List;
import com.example.demo.dto.ClassificationResponseDTO;

public interface ClassificationService {
    void processDocument(Long docId, String text);
    List<ClassificationResponseDTO> getResults(Long docId);
}