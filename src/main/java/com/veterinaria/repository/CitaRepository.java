package com.veterinaria.repository;

import com.veterinaria.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {
    
    List<Cita> findByClienteId(Long clienteId);
    
    List<Cita> findByMascotaId(Long mascotaId);
    
    List<Cita> findByVeterinarioId(Long veterinarioId);
    
    List<Cita> findByEstado(Cita.EstadoCita estado);
    
    @Query("SELECT c FROM Cita c WHERE c.fechaHora BETWEEN :fechaInicio AND :fechaFin ORDER BY c.fechaHora")
    List<Cita> findByFechaHoraBetween(@Param("fechaInicio") LocalDateTime fechaInicio, 
                                      @Param("fechaFin") LocalDateTime fechaFin);
    
    @Query("SELECT c FROM Cita c WHERE DATE(c.fechaHora) = DATE(:fecha) ORDER BY c.fechaHora")
    List<Cita> findByFecha(@Param("fecha") LocalDateTime fecha);
    
    @Query("SELECT c FROM Cita c WHERE c.veterinario.id = :veterinarioId AND DATE(c.fechaHora) = DATE(:fecha) ORDER BY c.fechaHora")
    List<Cita> findByVeterinarioAndFecha(@Param("veterinarioId") Long veterinarioId, 
                                         @Param("fecha") LocalDateTime fecha);
    
    @Query("SELECT c FROM Cita c WHERE c.estado = 'PROGRAMADA' AND c.fechaHora > CURRENT_TIMESTAMP ORDER BY c.fechaHora")
    List<Cita> findUpcomingCitas();
    
    @Query("SELECT c FROM Cita c WHERE c.estado = 'PROGRAMADA' AND c.fechaHora BETWEEN CURRENT_TIMESTAMP AND :fechaLimite ORDER BY c.fechaHora")
    List<Cita> findCitasProximas(@Param("fechaLimite") LocalDateTime fechaLimite);
    
    @Query("SELECT COUNT(c) FROM Cita c WHERE c.estado = :estado")
    Long countByEstado(@Param("estado") Cita.EstadoCita estado);
    
    @Query("SELECT COUNT(c) FROM Cita c WHERE DATE(c.fechaHora) = DATE(CURRENT_DATE)")
    Long countCitasHoy();
    
    @Query("SELECT c FROM Cita c WHERE c.cliente.id = :clienteId ORDER BY c.fechaHora DESC")
    List<Cita> findByClienteIdOrderByFechaDesc(@Param("clienteId") Long clienteId);
    
    @Query("SELECT c FROM Cita c WHERE c.mascota.id = :mascotaId ORDER BY c.fechaHora DESC")
    List<Cita> findByMascotaIdOrderByFechaDesc(@Param("mascotaId") Long mascotaId);
}