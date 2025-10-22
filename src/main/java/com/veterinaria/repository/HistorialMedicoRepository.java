package com.veterinaria.repository;

import com.veterinaria.model.HistorialMedico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HistorialMedicoRepository extends JpaRepository<HistorialMedico, Long> {
    
    List<HistorialMedico> findByMascotaId(Long mascotaId);
    
    List<HistorialMedico> findByVeterinarioId(Long veterinarioId);
    
    @Query("SELECT h FROM HistorialMedico h WHERE h.mascota.id = :mascotaId ORDER BY h.fechaCreacion DESC")
    List<HistorialMedico> findByMascotaIdOrderByFechaDesc(@Param("mascotaId") Long mascotaId);
    
    @Query("SELECT h FROM HistorialMedico h WHERE h.veterinario.id = :veterinarioId ORDER BY h.fechaCreacion DESC")
    List<HistorialMedico> findByVeterinarioIdOrderByFechaDesc(@Param("veterinarioId") Long veterinarioId);
    
    @Query("SELECT h FROM HistorialMedico h WHERE " +
           "LOWER(h.diagnostico) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(h.sintomas) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(h.tratamiento) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<HistorialMedico> searchHistorial(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT h FROM HistorialMedico h WHERE h.fechaCreacion BETWEEN :fechaInicio AND :fechaFin ORDER BY h.fechaCreacion DESC")
    List<HistorialMedico> findByFechaCreacionBetween(@Param("fechaInicio") LocalDateTime fechaInicio,
                                                     @Param("fechaFin") LocalDateTime fechaFin);
    
    @Query("SELECT COUNT(h) FROM HistorialMedico h WHERE h.mascota.id = :mascotaId")
    Long countByMascotaId(@Param("mascotaId") Long mascotaId);
    
    @Query("SELECT h FROM HistorialMedico h WHERE h.proximaVisita IS NOT NULL AND h.proximaVisita > CURRENT_TIMESTAMP ORDER BY h.proximaVisita")
    List<HistorialMedico> findWithUpcomingVisits();
    
    @Query("SELECT h FROM HistorialMedico h WHERE h.cita.id = :citaId")
    HistorialMedico findByCitaId(@Param("citaId") Long citaId);
}