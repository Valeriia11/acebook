package com.makersacademy.acebook.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;

@Controller
public class FaviconController {

    // Serve /favicon.ico directly from classpath static images to avoid 404s
    @GetMapping("/favicon.ico")
    public ResponseEntity<Resource> favicon() throws IOException {
        ClassPathResource img = new ClassPathResource("static/images/icon.jpeg");
        if (!img.exists()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        // No caching header changes here; the browser will cache as usual.
        return new ResponseEntity<>(img, headers, HttpStatus.OK);
    }
}
