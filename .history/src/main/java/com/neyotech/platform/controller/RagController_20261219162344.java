package com.neyotech.platform.controller;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import com.neyotech.platform.service.RagService;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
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
        return ingestFile(file, false);
    }

    @PostMapping(value = "/ollama/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public FileIngestionResult ingestOllamaFile(@RequestPart("file") MultipartFile file) {
        return ingestFile(file, true);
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

    @PostMapping("/ollama/documents")
    @ResponseStatus(HttpStatus.CREATED)
    public RagService.IngestionResult ingestOllama(@RequestBody IngestRequest request) {
        if (request.content() == null || request.content().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "content must not be blank");
        }

        try {
            return this.ragService.ingestOllama(request.content(), request.metadata());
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

    @PostMapping("/ollama/query")
    public RagService.QueryResult queryOllama(@RequestBody QueryRequest request) {
        if (request.query() == null || request.query().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "query must not be blank");
        }
        return this.ragService.queryOllama(request.query());
    }

    private FileIngestionResult ingestFile(MultipartFile file, boolean allowLegacyDoc) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "file must not be empty");
        }
        if (file.getSize() > this.maxFileSize.toBytes()) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "file exceeds the configured upload limit");
        }

        String fileName = cleanFileName(file.getOriginalFilename());
        String extension = StringUtils.getFilenameExtension(fileName);
        if (extension == null) {
            String supportedTypes = allowLegacyDoc ? ".pdf, .doc, or .docx" : ".pdf or .docx";
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "file must have a " + supportedTypes + " extension");
        }
        String normalizedExtension = extension.toLowerCase(Locale.ROOT);
        boolean isPdf = normalizedExtension.equals("pdf");
        boolean isWordDocument = normalizedExtension.equals("docx")
                || (allowLegacyDoc && normalizedExtension.equals("doc"));
        if (!isPdf && !isWordDocument) {
            String supportedTypes = allowLegacyDoc ? ".pdf, .doc, and .docx" : ".pdf and .docx";
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only " + supportedTypes + " files are supported");
        }

        List<Document> extractedDocuments;
        try {
            Resource resource = file.getResource();
            extractedDocuments = isPdf
                    ? new PagePdfDocumentReader(resource,
                            PdfDocumentReaderConfig.builder().withPagesPerDocument(1).build()).get()
                    : readWordDocument(resource, normalizedExtension);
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

        Map<String, String> metadata = Map.of("source_filename", fileName);
        RagService.IngestionResult result = allowLegacyDoc
                ? this.ragService.ingestOllamaDocuments(extractedDocuments, metadata)
                : this.ragService.ingestDocuments(extractedDocuments, metadata);
        return new FileIngestionResult(result.documentId(), result.chunksIndexed(), extractedDocuments.size());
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

    private List<Document> readWordDocument(Resource resource, String extension) {
        if (extension.equals("doc")) {
            try {
                Class<?> readerType = Class.forName("org.springframework.ai.reader.tika.TikaDocumentReader");
                Object reader = readerType.getConstructor(Resource.class).newInstance(resource);
                @SuppressWarnings("unchecked")
                List<Document> documents = (List<Document>) readerType.getMethod("get").invoke(reader);
                return documents;
            }
            catch (ReflectiveOperationException exception) {
                throw new IllegalArgumentException("Legacy DOC extraction requires the Tika document reader", exception);
            }
        }

        try (InputStream input = resource.getInputStream(); ZipInputStream zip = new ZipInputStream(input)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.getName().equals("word/document.xml")) {
                    var factory = DocumentBuilderFactory.newInstance();
                    factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
                    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
                    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
                    var xml = factory.newDocumentBuilder().parse(zip);
                    var textNodes = xml.getElementsByTagNameNS(
                            "http://schemas.openxmlformats.org/wordprocessingml/2006/main", "t");
                    StringBuilder text = new StringBuilder();
                    for (int i = 0; i < textNodes.getLength(); i++) {
                        text.append(textNodes.item(i).getTextContent());
                        text.append(' ');
                    }
                    return List.of(new Document(text.toString().trim()));
                }
            }
            throw new IllegalArgumentException("DOCX file does not contain document text");
        }
        catch (Exception exception) {
            throw new IllegalArgumentException("Could not read DOCX document", exception);
        }
    }
}
