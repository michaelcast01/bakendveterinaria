package com.veterinaria.repository;

import com.veterinaria.model.Mascota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MascotaRepository extends JpaRepository<Mascota, Long> {
    
    List<Mascota> findByClienteId(Long clienteId);
    
    List<Mascota> findByActivoTrue();
    
    List<Mascota> findByClienteIdAndActivoTrue(Long clienteId);
    
    @Query("SELECT m FROM Mascota m WHERE " +
           "LOWER(m.nombre) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(m.especie) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(m.raza) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Mascota> searchMascotas(@Param("searchTerm") String searchTerm);
    
    List<Mascota> findByEspecieIgnoreCase(String especie);
    
    List<Mascota> findByRazaIgnoreCase(String raza);
    
    @Query("SELECT COUNT(m) FROM Mascota m WHERE m.cliente.id = :clienteId AND m.activo = true")
    Long countMascotasByClienteId(@Param("clienteId") Long clienteId);
    
    @Query("SELECT COUNT(m) FROM Mascota m WHERE m.activo = true")
    Long countActiveMascotas();
    
    @Query("SELECT m FROM Mascota m WHERE m.activo = true ORDER BY m.fechaCreacion DESC")
    List<Mascota> findRecentActiveMascotas();
    
    @Query("SELECT DISTINCT m.especie FROM Mascota m WHERE m.activo = true ORDER BY m.especie")
    List<String> findAllEspecies();
    
    @Query("SELECT DISTINCT m.raza FROM Mascota m WHERE m.especie = :especie AND m.activo = true ORDER BY m.raza")
    List<String> findRazasByEspecie(@Param("especie") String especie);
}