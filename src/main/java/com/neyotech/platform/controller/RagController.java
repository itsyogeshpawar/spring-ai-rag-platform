package com.neyotech.platform.controller;

import java.util.List;
import java.util.Map;
import java.util.Locale;

import com.neyotech.platform.service.RagService;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.util.unit.DataSize;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Value;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;
    private final DataSize maxFileSize;

    public RagController(
            RagService ragService,
            @Value("${spring.servlet.multipart.max-file-size:25MB}") DataSize maxFileSize) {
        this.ragService = ragService;
        this.maxFileSize = maxFileSize;
    }

    @PostMapping(value = "/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public FileIngestionResult ingestFile(@RequestPart("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "file must not be empty");
        }
        if (file.getSize() > this.maxFileSize.toBytes()) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "file exceeds the configured upload limit");
        }

        String fileName = cleanFileName(file.getOriginalFilename());
        String extension = StringUtils.getFilenameExtension(fileName);
        if (extension == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "file must have a .pdf or .docx extension");
        }
        String normalizedExtension = extension.toLowerCase(Locale.ROOT);
        if (!normalizedExtension.equals("pdf") && !normalizedExtension.equals("docx")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only .pdf and .docx files are supported");
        }

        Resource resource = file.getResource();
        List<Document> extractedDocuments;
        try {
            extractedDocuments = normalizedExtension.equals("pdf")
                    ? new PagePdfDocumentReader(resource,
                            PdfDocumentReaderConfig.builder().withPagesPerDocument(1).build()).get()
                    : new TikaDocumentReader(resource).get();
        }
        catch (RuntimeException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Could not extract text from the uploaded file", exception);
        }

        if (extractedDocuments.stream()
                .noneMatch(document -> document.getText() != null && !document.getText().isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "No extractable text found; scanned PDFs require OCR");
        }

        RagService.IngestionResult result = this.ragService.ingestDocuments(
                extractedDocuments, Map.of("source_filename", fileName));
        return new FileIngestionResult(result.documentId(), result.chunksIndexed(), extractedDocuments.size());
    }

    @PostMapping("/documents")
    @ResponseStatus(HttpStatus.CREATED)
    public RagService.IngestionResult ingest(@RequestBody IngestRequest request) {
        if (request.content() == null || request.content().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "content must not be blank");
        }

        try {
            return this.ragService.ingest(request.content(), request.metadata());
        }
        catch (RagService.InvalidDocumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
    }

    @PostMapping("/query")
    public RagService.QueryResult query(@RequestBody QueryRequest request) {
        if (request.query() == null || request.query().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "query must not be blank");
        }
        return this.ragService.query(request.query());
    }

    public record IngestRequest(String content, Map<String, String> metadata) {
    }

    public record QueryRequest(String query) {
    }

    public record FileIngestionResult(String documentId, int chunksIndexed, int extractedSegments) {
    }

    private String cleanFileName(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "uploaded file must have a filename");
        }

        String normalized = StringUtils.cleanPath(originalFilename).replace('\\', '/');
        return normalized.substring(normalized.lastIndexOf('/') + 1);
    }
}
