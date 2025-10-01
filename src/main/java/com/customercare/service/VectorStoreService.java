package com.customercare.service;

import com.customercare.model.Document;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class VectorStoreService {

    @Autowired
    private EmbeddingService embeddingService;

    @Value("${data.vector.store.path}")
    private String vectorStorePath;

    @Value("${rag.top.k}")
    private int topK;

    private List<Document> documents = new ArrayList<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        loadVectorStore();
    }

    public void addDocument(Document document) {
        documents.add(document);
        saveVectorStore();
    }

    public void addDocuments(List<Document> docs) {
        documents.addAll(docs);
        saveVectorStore();
    }

    public List<Document> searchSimilar(String query) {
        // Return empty list if no documents are available
        if (documents.isEmpty()) {
            return new ArrayList<>();
        }
        
        double[] queryEmbedding = embeddingService.generateEmbedding(query);

        return documents.stream()
                .map(doc -> {
                    double similarity = embeddingService.cosineSimilarity(queryEmbedding, doc.getEmbedding());
                    doc.setContent(doc.getContent()); // Keep original content
                    return Map.entry(doc, similarity);
                })
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(topK)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    public void clearStore() {
        documents.clear();
        saveVectorStore();
    }

    private void saveVectorStore() {
        try {
            File storeFile = new File(vectorStorePath + "/documents.json");
            storeFile.getParentFile().mkdirs();
            objectMapper.writeValue(storeFile, documents);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save vector store", e);
        }
    }

    private void loadVectorStore() {
        try {
            File storeFile = new File(vectorStorePath + "/documents.json");
            if (storeFile.exists()) {
                documents = objectMapper.readValue(storeFile, new TypeReference<List<Document>>() {});
            }
        } catch (IOException e) {
            // If file doesn't exist or is corrupted, start with empty store
            documents = new ArrayList<>();
        }
    }

    public int getDocumentCount() {
        return documents.size();
    }
}

