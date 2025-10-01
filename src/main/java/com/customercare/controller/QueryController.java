package com.customercare.controller;

import com.customercare.model.QueryRequest;
import com.customercare.model.QueryResponse;
import com.customercare.service.RAGService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class QueryController {

    private static final Logger logger = LoggerFactory.getLogger(QueryController.class);

    @Autowired
    private RAGService ragService;

    @PostMapping("/query")
    public ResponseEntity<QueryResponse> processQuery(@RequestBody QueryRequest request) {
        logger.info("Received query: {}", request.getQuery());
        
        QueryResponse response = ragService.processQuery(request.getQuery());
        
        logger.info("Response: {} (latency: {}ms)", response.getAnswer(), response.getLatencyMs());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Voice RAG Assistant is running!");
    }
}

