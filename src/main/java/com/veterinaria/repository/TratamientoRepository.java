package com.veterinaria.repository;

import com.veterinaria.model.Tratamiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TratamientoRepository extends JpaRepository<Tratamiento, Long> {
    
    List<Tratamiento> findByHistorialMedicoId(Long historialMedicoId);
    
    List<Tratamiento> findByVeterinarioId(Long veterinarioId);
    
    List<Tratamiento> findByEstado(Tratamiento.EstadoTratamiento estado);
    
    @Query("SELECT t FROM Tratamiento t WHERE t.historialMedico.mascota.id = :mascotaId ORDER BY t.fechaInicio DESC")
    List<Tratamiento> findByMascotaId(@Param("mascotaId") Long mascotaId);
    
    @Query("SELECT t FROM Tratamiento t WHERE t.estado = 'ACTIVO' ORDER BY t.fechaInicio DESC")
    List<Tratamiento> findActiveTratamientos();
    
    @Query("SELECT t FROM Tratamiento t WHERE " +
           "LOWER(t.nombre) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.descripcion) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.medicamentos) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Tratamiento> searchTratamientos(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT t FROM Tratamiento t WHERE t.fechaInicio BETWEEN :fechaInicio AND :fechaFin ORDER BY t.fechaInicio DESC")
    List<Tratamiento> findByFechaInicioBetween(@Param("fechaInicio") LocalDateTime fechaInicio,
                                               @Param("fechaFin") LocalDateTime fechaFin);
    
    @Query("SELECT COUNT(t) FROM Tratamiento t WHERE t.estado = :estado")
    Long countByEstado(@Param("estado") Tratamiento.EstadoTratamiento estado);
    
    @Query("SELECT t FROM Tratamiento t WHERE t.veterinario.id = :veterinarioId AND t.estado = 'ACTIVO' ORDER BY t.fechaInicio DESC")
    List<Tratamiento> findActiveByVeterinarioId(@Param("veterinarioId") Long veterinarioId);
    
    @Query("SELECT COUNT(t) FROM Tratamiento t WHERE t.historialMedico.id = :historialMedicoId")
    Long countByHistorialMedicoId(@Param("historialMedicoId") Long historialMedicoId);
}