package com.hr.assistance.controller;

import com.hr.assistance.service.DocumentIngestionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DocumentController {

    private final DocumentIngestionService documentIngestionService;

    public DocumentController(DocumentIngestionService documentIngestionService) {
        this.documentIngestionService = documentIngestionService;
    }

    @PostMapping("/api/documents/ingest")
    public String ingestDocument() {
        return documentIngestionService.ingestLeavePolicy();
    }
}
