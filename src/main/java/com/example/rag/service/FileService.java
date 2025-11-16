package com.example.rag.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.rag.client.EmbedClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileService {
    private final ChunkService chunkService;
    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;
    private final Cloudinary cloudinary;
    private final Tika tika = new Tika();
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "text/plain",
            "text/csv",
            "application/json",
            "application/xml",
            "text/markdown"
    );

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "txt", "csv", "json", "xml", "md", "java", "py", "js", "html", "css"
    );

    public String processFile(MultipartFile file) {
        try {
            // Check if file is empty
            if (file.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot upload empty file");
            }

            // Validate file type
            String contentType = file.getContentType();
            log.info("File content type: " + contentType);
            if (contentType == null || !isValidContentType(contentType)) {
                throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                        "Unsupported file type. Allowed types: " + String.join(", ", ALLOWED_EXTENSIONS));
            }

            // Validate file extension
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !hasValidExtension(originalFilename)) {
                throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                        "Invalid file extension. Allowed extensions: " + String.join(", ", ALLOWED_EXTENSIONS));
            }

            // Process the file
            String text = new String(file.getBytes(), StandardCharsets.UTF_8);
            List<String> chunks = chunkService.chunkText(text, 600);
            int idx = 0;
            for (String chunk : chunks) {
                float[] emb = embeddingService.embed(chunk);
                log.info("Chunk {} and embedding: {}", idx,emb);
                vectorStoreService.saveChunk(originalFilename, idx++, chunk, emb);
            }
            return "Successfully processed " + chunks.size() + " chunks from " + originalFilename;

        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error processing file: " + e.getMessage(), e);
        }
    }

    public String uploadFile(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) throw new IllegalArgumentException("File name is null");

        // Clean double .pdf.pdf
        String publicId = originalFilename;
        if (publicId.toLowerCase().endsWith(".pdf.pdf")) {
            publicId = publicId.substring(0, publicId.length() - 4);
        }

        // Force raw for documents
        String resourceType = "auto";
        String ext = publicId.substring(publicId.lastIndexOf(".") + 1).toLowerCase();
        if (Set.of("pdf", "doc", "docx", "txt", "csv", "xls", "xlsx", "ppt", "pptx").contains(ext)) {
            resourceType = "raw";
        }

        Map uploadResult = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap(
                        "resource_type", resourceType,
                        "folder", "rag-uploads/",
                        "public_id", publicId,
                        "overwrite", true,
                        "invalidate", true
                )
        );

        return (String) uploadResult.get("secure_url");
    }

    public boolean deleteFile(String fileUrl) {
        log.info("Deleting file from Cloudinary: {}", fileUrl);
        if (fileUrl == null || fileUrl.isEmpty()) return false;

        try {
            // Extract public_id from URL
            String publicId = extractPublicId(fileUrl);
            if (publicId == null) {
                log.warn("Could not extract publicId from URL: {}", fileUrl);
                return false;
            }
            log.info("Extracted publicId: {}", publicId);
            // Auto-detect resource type
            String resourceType = publicId.matches(".*\\.(pdf|doc|docx|txt|csv|xls|xlsx|ppt|pptx|zip)$")
                    ? "raw" : "image";

            Map result = cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.asMap(
                            "resource_type", resourceType,
                            "invalidate", true  // Purge from CDN
                    )
            );

            String status = (String) result.get("result");
            log.info("Cloudinary delete result for {}: {}", publicId, status);
            return "ok".equals(status) || "not found".equals(status);

        } catch (Exception e) {
            log.error("Failed to delete file from Cloudinary", e);
            return false;
        }
    }

    // Helper method
    private String extractPublicId(String url) {
        if (url == null || !url.contains("/upload/")) return null;

        try {
            int start = url.indexOf("/upload/") + 8;
            int versionEnd = url.indexOf('/', start);
            if (versionEnd == -1) versionEnd = url.length();

            String encoded = url.substring(versionEnd + 1);
            return URLDecoder.decode(encoded, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Failed to extract publicId", e);
            return null;
        }
    }

    public String extractText(MultipartFile file) throws IOException, TikaException {
        return tika.parseToString(file.getInputStream());
    }

    private boolean isValidContentType(String contentType) {
        return ALLOWED_CONTENT_TYPES.stream().anyMatch(contentType::startsWith) ||
                contentType.startsWith("text/");
    }

    private boolean hasValidExtension(String filename) {
        String extension = "";
        int i = filename.lastIndexOf('.');
        if (i > 0) {
            extension = filename.substring(i + 1).toLowerCase();
        }
        return ALLOWED_EXTENSIONS.contains(extension);
    }
}
