package com.veterinaria.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
@Tag(name = "Públicos", description = "Endpoints públicos de información general")
@CrossOrigin(origins = "*", maxAge = 3600)
public class PublicController {

    @GetMapping("/info")
    @Operation(summary = "Información del sistema", description = "Obtiene información general del sistema veterinaria")
    @ApiResponse(responseCode = "200", description = "Información obtenida exitosamente")
    public ResponseEntity<Map<String, Object>> getSystemInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("applicationName", "Sistema Veterinaria");
        info.put("version", "1.0.0");
        info.put("description", "API REST para gestión veterinaria");
        info.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        info.put("status", "running");
        
        return ResponseEntity.ok(info);
    }

    @GetMapping("/health")
    @Operation(summary = "Estado de salud", description = "Verifica el estado de salud de la API")
    @ApiResponse(responseCode = "200", description = "Sistema funcionando correctamente")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        health.put("service", "veterinaria-api");
        
        return ResponseEntity.ok(health);
    }

    @GetMapping("/features")
    @Operation(summary = "Características del sistema", description = "Lista las características principales del sistema")
    @ApiResponse(responseCode = "200", description = "Lista de características obtenida exitosamente")
    public ResponseEntity<Map<String, Object>> getFeatures() {
        Map<String, Object> features = new HashMap<>();
        features.put("authentication", true);
        features.put("clientManagement", true);
        features.put("petManagement", true);
        features.put("appointmentManagement", true);
        features.put("medicalHistory", true);
        features.put("treatmentTracking", true);
        features.put("swagger", true);
        features.put("cors", true);
        
        return ResponseEntity.ok(features);
    }

    @GetMapping("/version")
    @Operation(summary = "Versión de la API", description = "Obtiene la versión actual de la API")
    @ApiResponse(responseCode = "200", description = "Versión obtenida exitosamente")
    public ResponseEntity<Map<String, Object>> getVersion() {
        Map<String, Object> version = new HashMap<>();
        version.put("api", "1.0.0");
        version.put("buildDate", "2024-10-13");
        version.put("spring", "3.2.0");
        version.put("java", "17");
        
        return ResponseEntity.ok(version);
    }
}