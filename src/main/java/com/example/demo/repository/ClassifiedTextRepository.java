package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.ClassifiedText;

public interface ClassifiedTextRepository extends JpaRepository<ClassifiedText, Long> {
    List<ClassifiedText> findByDocumentId(Long documentId);
}
