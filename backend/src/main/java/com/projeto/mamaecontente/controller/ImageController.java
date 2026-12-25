package com.projeto.mamaecontente.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.projeto.mamaecontente.service.StorageService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@AllArgsConstructor
public class ImageController {

    private static final Logger log = LoggerFactory.getLogger(ImageController.class);
    private final StorageService storageService;

    @PreAuthorize("hasAnyRole('COMERCIAL_ARTESANATO_CADASTRAR','ONG_ITEMDOACAO_CADASTRAR')")
    @PostMapping
    public ResponseEntity<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            String url = storageService.upload(file);
            return ResponseEntity.ok(Collections.singletonMap("url", url));
        } catch (IOException e) {
            log.error("Erro ao fazer upload de imagem", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
