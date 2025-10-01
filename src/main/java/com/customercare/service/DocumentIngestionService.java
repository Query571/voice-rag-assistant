package com.customercare.service;

import com.customercare.model.Document;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Stream;

@Service
public class DocumentIngestionService {

    private static final Logger logger = LoggerFactory.getLogger(DocumentIngestionService.class);

    @Autowired
    private VectorStoreService vectorStoreService;

    @Autowired
    private EmbeddingService embeddingService;

    @Value("${data.faq.path}")
    private String faqPath;

    @Value("${rag.chunk.size}")
    private int chunkSize;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void ingestDocuments() {
        try {
            logger.info("Starting document ingestion from: {}", faqPath);
            
            File faqDir = new File(faqPath);
            if (!faqDir.exists()) {
                logger.warn("FAQ directory not found, skipping ingestion");
                return;
            }

            List<Document> documents = new ArrayList<>();

            // Load FAQ JSON files
            try (Stream<Path> paths = Files.walk(Paths.get(faqPath))) {
                paths.filter(Files::isRegularFile)
                        .filter(path -> path.toString().endsWith(".json"))
                        .forEach(path -> {
                            try {
                                List<Map<String, String>> faqs = objectMapper.readValue(
                                        path.toFile(),
                                        new TypeReference<List<Map<String, String>>>() {}
                                );

                                for (Map<String, String> faq : faqs) {
                                    String content = faq.get("question") + "\n" + faq.get("answer");
                                    
                                    try {
                                        double[] embedding = embeddingService.generateEmbedding(content);

                                        Document doc = Document.builder()
                                                .id(UUID.randomUUID().toString())
                                                .content(content)
                                                .source(faq.getOrDefault("category", "FAQ"))
                                                .category(faq.getOrDefault("category", "General"))
                                                .embedding(embedding)
                                                .build();

                                        documents.add(doc);
                                    } catch (Exception e) {
                                        logger.warn("Failed to generate embedding for document, skipping: {}", e.getMessage());
                                    }
                                }
                            } catch (IOException e) {
                                logger.error("Error loading FAQ file: {}", path, e);
                            }
                        });
            }

            // Load text and markdown files
            try (Stream<Path> paths = Files.walk(Paths.get(faqPath))) {
                paths.filter(Files::isRegularFile)
                        .filter(path -> path.toString().endsWith(".txt") || path.toString().endsWith(".md"))
                        .forEach(path -> {
                            try {
                                String content = Files.readString(path);
                                String fileName = path.getFileName().toString();
                                
                                // Chunk the document
                                List<String> chunks = chunkDocument(content);
                                
                                for (String chunk : chunks) {
                                    try {
                                        double[] embedding = embeddingService.generateEmbedding(chunk);

                                        Document doc = Document.builder()
                                                .id(UUID.randomUUID().toString())
                                                .content(chunk)
                                                .source(fileName.replaceAll("\\.(txt|md)$", ""))
                                                .category("Document")
                                                .embedding(embedding)
                                                .build();

                                        documents.add(doc);
                                    } catch (Exception e) {
                                        logger.warn("Failed to generate embedding for document, skipping: {}", e.getMessage());
                                    }
                                }
                            } catch (IOException e) {
                                logger.error("Error loading document: {}", path, e);
                            }
                        });
            }

            if (!documents.isEmpty()) {
                vectorStoreService.clearStore();
                vectorStoreService.addDocuments(documents);
                logger.info("Successfully ingested {} documents", documents.size());
            } else {
                logger.warn("No documents were ingested. Check your OpenAI API key configuration.");
            }

        } catch (Exception e) {
            logger.error("Error during document ingestion: {}", e.getMessage());
            logger.warn("Application will start without pre-loaded documents. You can reingest later via /api/admin/reingest");
        }
    }

    private List<String> chunkDocument(String content) {
        List<String> chunks = new ArrayList<>();
        String[] sentences = content.split("(?<=[.!?])\\s+");
        
        StringBuilder currentChunk = new StringBuilder();
        
        for (String sentence : sentences) {
            if (currentChunk.length() + sentence.length() > chunkSize && currentChunk.length() > 0) {
                chunks.add(currentChunk.toString().trim());
                currentChunk = new StringBuilder();
            }
            currentChunk.append(sentence).append(" ");
        }
        
        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString().trim());
        }
        
        return chunks;
    }

    public void reingest() {
        ingestDocuments();
    }
}

