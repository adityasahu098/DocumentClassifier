package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "classified_text")
public class ClassifiedText {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "document_id")
    private Long documentId;

    @Column(name = "text_chunk", columnDefinition = "TEXT")
    private String textChunk;

    @Column(name = "assigned_topic")
    private String assignedTopic;

    private double confidence;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getDocumentId() {
		return documentId;
	}

	public void setDocumentId(Long documentId) {
		this.documentId = documentId;
	}

	public String getTextChunk() {
		return textChunk;
	}

	public void setTextChunk(String textChunk) {
		this.textChunk = textChunk;
	}

	public String getAssignedTopic() {
		return assignedTopic;
	}

	public void setAssignedTopic(String assignedTopic) {
		this.assignedTopic = assignedTopic;
	}

	public double getConfidence() {
		return confidence;
	}

	public void setConfidence(double confidence) {
		this.confidence = confidence;
	}

    // getters setters
}