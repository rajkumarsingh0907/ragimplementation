package com.hr.assistance.service;

import com.hr.assistance.config.RagProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DocumentIngestionService {

    private static final Logger log =
            LoggerFactory.getLogger(DocumentIngestionService.class);

    private static final String SOURCE_FILE_NAME = "company-leave-policy.pdf";
    private static final String DOCUMENT_TYPE = "HR_LEAVE_POLICY";

    private final VectorStore vectorStore;
    private final RagProperties ragProperties;

    public DocumentIngestionService(VectorStore vectorStore, RagProperties ragProperties) {
        this.vectorStore = vectorStore;
        this.ragProperties = ragProperties;
    }

    public String ingestLeavePolicy() {
        ClassPathResource resource = new ClassPathResource(ragProperties.documentPath());
        PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource);

        List<Document> pages = pdfReader.get();

        log.info("No. of document pages " + pages.size());

        String documentId = UUID.randomUUID().toString();
        String ingestedAt = Instant.now().toString();

        List<Document> enrichedPages = pages.stream()
                .map(document -> addMetadata(document, documentId, ingestedAt))
                .toList();

        TokenTextSplitter textSplitter = new TokenTextSplitter();
        List<Document> chunks = textSplitter.apply(enrichedPages);

        vectorStore.add(chunks);

        return "Successfully ingested " + chunks.size() + " chunks from " + SOURCE_FILE_NAME;
    }


    private Document addMetadata(Document document, String documentId, String ingestedAt) {

        Map<String, Object> metadata = new HashMap<>(document.getMetadata());
        metadata.put("documentId", documentId);
        metadata.put("source", SOURCE_FILE_NAME);
        metadata.put("documentType", DOCUMENT_TYPE);
        metadata.put("ingestedAt", ingestedAt);

        return new Document(document.getText(), metadata);
    }
}
