package com.veterinaria.controller;

import com.veterinaria.dto.MascotaDTO;
import com.veterinaria.service.MascotaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/mascotas")
@Tag(name = "Mascotas", description = "Gestión de mascotas")
@CrossOrigin(origins = "*", maxAge = 3600)
public class MascotaController {

    @Autowired
    private MascotaService mascotaService;

    @GetMapping
    @Operation(summary = "Listar todas las mascotas", description = "Obtiene una lista de todas las mascotas registradas")
    @ApiResponse(responseCode = "200", description = "Lista de mascotas obtenida exitosamente")
    public ResponseEntity<List<MascotaDTO>> getAllMascotas() {
        List<MascotaDTO> mascotas = mascotaService.findAll();
        return ResponseEntity.ok(mascotas);
    }

    @GetMapping("/activas")
    @Operation(summary = "Listar mascotas activas", description = "Obtiene una lista de todas las mascotas activas")
    @ApiResponse(responseCode = "200", description = "Lista de mascotas activas obtenida exitosamente")
    public ResponseEntity<List<MascotaDTO>> getActiveMascotas() {
        List<MascotaDTO> mascotas = mascotaService.findActiveMascotas();
        return ResponseEntity.ok(mascotas);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener mascota por ID", description = "Obtiene una mascota específica por su ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Mascota encontrada"),
        @ApiResponse(responseCode = "404", description = "Mascota no encontrada")
    })
    public ResponseEntity<MascotaDTO> getMascotaById(
            @Parameter(description = "ID de la mascota") @PathVariable Long id) {
        Optional<MascotaDTO> mascota = mascotaService.findById(id);
        return mascota.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(summary = "Obtener mascotas por cliente", description = "Obtiene todas las mascotas de un cliente específico")
    @ApiResponse(responseCode = "200", description = "Lista de mascotas del cliente obtenida exitosamente")
    public ResponseEntity<List<MascotaDTO>> getMascotasByClienteId(
            @Parameter(description = "ID del cliente") @PathVariable Long clienteId) {
        List<MascotaDTO> mascotas = mascotaService.findByClienteId(clienteId);
        return ResponseEntity.ok(mascotas);
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar mascotas", description = "Busca mascotas por nombre, especie o raza")
    @ApiResponse(responseCode = "200", description = "Búsqueda realizada exitosamente")
    public ResponseEntity<List<MascotaDTO>> searchMascotas(
            @Parameter(description = "Término de búsqueda") @RequestParam String q) {
        List<MascotaDTO> mascotas = mascotaService.searchMascotas(q);
        return ResponseEntity.ok(mascotas);
    }

    @GetMapping("/especies")
    @Operation(summary = "Listar especies", description = "Obtiene todas las especies de mascotas registradas")
    @ApiResponse(responseCode = "200", description = "Lista de especies obtenida exitosamente")
    public ResponseEntity<List<String>> getEspecies() {
        List<String> especies = mascotaService.findAllEspecies();
        return ResponseEntity.ok(especies);
    }

    @GetMapping("/razas/{especie}")
    @Operation(summary = "Listar razas por especie", description = "Obtiene todas las razas de una especie específica")
    @ApiResponse(responseCode = "200", description = "Lista de razas obtenida exitosamente")
    public ResponseEntity<List<String>> getRazasByEspecie(
            @Parameter(description = "Nombre de la especie") @PathVariable String especie) {
        List<String> razas = mascotaService.findRazasByEspecie(especie);
        return ResponseEntity.ok(razas);
    }

    @PostMapping
    @Operation(summary = "Crear nueva mascota", description = "Registra una nueva mascota en el sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Mascota creada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    public ResponseEntity<Map<String, Object>> createMascota(@Valid @RequestBody MascotaDTO mascotaDTO) {
        try {
            MascotaDTO nuevaMascota = mascotaService.createMascota(mascotaDTO);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Mascota creada exitosamente");
            response.put("mascota", nuevaMascota);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (IllegalArgumentException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar mascota", description = "Actualiza los datos de una mascota existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Mascota actualizada exitosamente"),
        @ApiResponse(responseCode = "404", description = "Mascota no encontrada"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    public ResponseEntity<Map<String, Object>> updateMascota(
            @Parameter(description = "ID de la mascota") @PathVariable Long id,
            @Valid @RequestBody MascotaDTO mascotaDTO) {
        try {
            MascotaDTO mascotaActualizada = mascotaService.updateMascota(id, mascotaDTO);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Mascota actualizada exitosamente");
            response.put("mascota", mascotaActualizada);
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar mascota", description = "Desactiva una mascota (eliminación lógica)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Mascota eliminada exitosamente"),
        @ApiResponse(responseCode = "404", description = "Mascota no encontrada")
    })
    public ResponseEntity<Map<String, Object>> deleteMascota(
            @Parameter(description = "ID de la mascota") @PathVariable Long id) {
        try {
            mascotaService.deleteMascota(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Mascota eliminada exitosamente");
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    @PatchMapping("/{id}/activar")
    @Operation(summary = "Activar mascota", description = "Activa una mascota previamente desactivada")
    @ApiResponse(responseCode = "200", description = "Mascota activada exitosamente")
    public ResponseEntity<Map<String, Object>> activateMascota(
            @Parameter(description = "ID de la mascota") @PathVariable Long id) {
        try {
            mascotaService.activateMascota(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Mascota activada exitosamente");
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    @GetMapping("/estadisticas")
    @Operation(summary = "Obtener estadísticas de mascotas", description = "Obtiene estadísticas generales de las mascotas")
    @ApiResponse(responseCode = "200", description = "Estadísticas obtenidas exitosamente")
    public ResponseEntity<Map<String, Object>> getEstadisticas() {
        Long totalActivas = mascotaService.countActiveMascotas();
        
        Map<String, Object> estadisticas = new HashMap<>();
        estadisticas.put("totalMascotasActivas", totalActivas);
        
        return ResponseEntity.ok(estadisticas);
    }
}