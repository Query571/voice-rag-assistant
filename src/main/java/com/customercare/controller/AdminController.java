package com.customercare.controller;

import com.customercare.service.DocumentIngestionService;
import com.customercare.service.VectorStoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private DocumentIngestionService ingestionService;

    @Autowired
    private VectorStoreService vectorStoreService;

    @PostMapping("/reingest")
    public ResponseEntity<Map<String, String>> reingestDocuments() {
        ingestionService.reingest();
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Documents reingested successfully"
        ));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(Map.of(
                "documentCount", vectorStoreService.getDocumentCount(),
                "status", "active"
        ));
    }
}

