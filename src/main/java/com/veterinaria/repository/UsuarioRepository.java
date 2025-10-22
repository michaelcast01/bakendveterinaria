package com.veterinaria.repository;

import com.veterinaria.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    Optional<Usuario> findByUsername(String username);
    
    Optional<Usuario> findByEmail(String email);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    List<Usuario> findByActivoTrue();
    
    List<Usuario> findByTipoUsuario(String tipoUsuario);
    
    @Query("SELECT u FROM Usuario u WHERE u.tipoUsuario = :tipoUsuario AND u.activo = true")
    List<Usuario> findActiveUsersByType(@Param("tipoUsuario") String tipoUsuario);
    
    @Query("SELECT u FROM Usuario u WHERE " +
           "LOWER(u.nombre) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.apellido) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Usuario> searchUsers(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.tipoUsuario = :tipoUsuario AND u.activo = true")
    Long countActiveUsersByType(@Param("tipoUsuario") String tipoUsuario);
}