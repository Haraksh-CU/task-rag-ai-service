package com.example.rag.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TextExtractorService {

    private static final List<String> IMAGE_EXTENSIONS = Arrays.asList(
        "jpg", "jpeg", "png", "gif", "bmp", "tiff", "webp"
    );

    private boolean isImage(String filename) {
        String extension = FilenameUtils.getExtension(filename).toLowerCase();
        return IMAGE_EXTENSIONS.contains(extension);
    }

    public String extract(MultipartFile file) throws IOException {
        if (file == null || file.getOriginalFilename() == null) {
            log.warn("Received null file or filename");
            return "";
        }
        String filename = file.getOriginalFilename().toLowerCase();

        log.info("Extracting text from: {}", filename);

        if (filename.endsWith(".pdf")) {
            return extractFromPdf(file);
        } else if (filename.endsWith(".doc") || filename.endsWith(".docx")) {
            return extractFromDocx(file);
        } else if (filename.endsWith(".txt")) {
            return extractFromTxt(file);
        }
        log.warn("Unsupported file type: {}", filename);
        return ""; // Empty for unsupported
    }

    private String extractFromPdf(MultipartFile file) throws IOException {
        try (PDDocument doc = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(doc);
        }
    }

    private String extractFromTxt(MultipartFile file) throws IOException {
        return new String(file.getBytes(), StandardCharsets.UTF_8)
                .lines()
                .collect(Collectors.joining("\n"));
    }

    private String extractFromDocx(MultipartFile file) throws IOException {
        try (XWPFDocument doc = new XWPFDocument(file.getInputStream());
             XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {
            return extractor.getText();
        }
    }
}