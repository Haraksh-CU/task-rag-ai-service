//package com.example.rag.config;
//
//import org.springframework.boot.web.servlet.MultipartConfigFactory;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.util.unit.DataSize;
//
//import jakarta.servlet.MultipartConfigElement;
//
//@Configuration
//public class MultipartConfig {
//
//    @Bean
//    public MultipartConfigElement multipartConfigElement() {
//        MultipartConfigFactory factory = new MultipartConfigFactory();
//        // Max file size: 10MB
//        factory.setMaxFileSize(DataSize.ofMegabytes(10));
//        // Max request size: 10MB
//        factory.setMaxRequestSize(DataSize.ofMegabytes(10));
//        // Set the location where files will be temporarily stored
//        factory.setLocation(System.getProperty("java.io.tmpdir"));
//        return factory.createMultipartConfig();
//    }
//}