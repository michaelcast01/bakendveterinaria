package com.veterinaria.repository;

import com.veterinaria.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    
    Optional<Cliente> findByDocumento(String documento);
    
    boolean existsByDocumento(String documento);
    
    List<Cliente> findByActivoTrue();
    
    @Query("SELECT c FROM Cliente c WHERE " +
           "LOWER(c.nombre) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.apellido) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.documento) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.telefono) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Cliente> searchClientes(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT c FROM Cliente c WHERE c.activo = true ORDER BY c.fechaCreacion DESC")
    List<Cliente> findRecentActiveClientes();
    
    @Query("SELECT COUNT(c) FROM Cliente c WHERE c.activo = true")
    Long countActiveClientes();
    
    @Query("SELECT c FROM Cliente c JOIN c.mascotas m WHERE m.id = :mascotaId")
    Optional<Cliente> findByMascotaId(@Param("mascotaId") Long mascotaId);
    
    List<Cliente> findByEmailContainingIgnoreCase(String email);
    
    List<Cliente> findByTelefonoContaining(String telefono);
}