package com.veterinaria.service;

import com.veterinaria.dto.*;
import com.veterinaria.model.Usuario;
import com.veterinaria.repository.UsuarioRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private com.veterinaria.repository.RolesRepository rolesRepository;

    public List<UsuarioDTO> findAll() {
        return usuarioRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<UsuarioDTO> findActiveUsers() {
        return usuarioRepository.findByActivoTrue().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<UsuarioDTO> findById(Long id) {
        return usuarioRepository.findById(id)
                .map(this::convertToDto);
    }

    public Optional<UsuarioDTO> findByUsername(String username) {
        return usuarioRepository.findByUsername(username)
                .map(this::convertToDto);
    }

    public Optional<UsuarioDTO> findByEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .map(this::convertToDto);
    }

    public List<UsuarioDTO> findByTipoUsuario(String tipoUsuario) {
        return usuarioRepository.findByTipoUsuario(tipoUsuario).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<UsuarioDTO> searchUsers(String searchTerm) {
        return usuarioRepository.searchUsers(searchTerm).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public UsuarioDTO createUser(RegisterDTO registerDTO) {
        if (usuarioRepository.existsByUsername(registerDTO.getUsername())) {
            throw new IllegalArgumentException("El nombre de usuario ya existe");
        }
        if (usuarioRepository.existsByEmail(registerDTO.getEmail())) {
            throw new IllegalArgumentException("El email ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(registerDTO.getUsername());
        usuario.setEmail(registerDTO.getEmail());
        usuario.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        usuario.setNombre(registerDTO.getNombre());
        usuario.setApellido(registerDTO.getApellido());
        usuario.setTelefono(registerDTO.getTelefono());
        usuario.setTipoUsuario(registerDTO.getTipoUsuario());
        if (registerDTO.getRoleId() != null) {
            rolesRepository.findById(registerDTO.getRoleId()).ifPresent(usuario::setRole);
        }
        usuario.setActivo(true);

        Usuario savedUsuario = usuarioRepository.save(usuario);
        return convertToDto(savedUsuario);
    }

    public UsuarioDTO updateUser(Long id, UsuarioDTO usuarioDTO) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        // Verificar si el username ya existe en otro usuario
        if (!usuario.getUsername().equals(usuarioDTO.getUsername()) && 
            usuarioRepository.existsByUsername(usuarioDTO.getUsername())) {
            throw new IllegalArgumentException("El nombre de usuario ya existe");
        }

        // Verificar si el email ya existe en otro usuario
        if (!usuario.getEmail().equals(usuarioDTO.getEmail()) && 
            usuarioRepository.existsByEmail(usuarioDTO.getEmail())) {
            throw new IllegalArgumentException("El email ya está registrado");
        }

        usuario.setUsername(usuarioDTO.getUsername());
        usuario.setEmail(usuarioDTO.getEmail());
        usuario.setNombre(usuarioDTO.getNombre());
        usuario.setApellido(usuarioDTO.getApellido());
        usuario.setTelefono(usuarioDTO.getTelefono());
        if (usuarioDTO.getTipoUsuario() != null) {
            usuario.setTipoUsuario(usuarioDTO.getTipoUsuario());
        }
        if (usuarioDTO.getRoleId() != null) {
            rolesRepository.findById(usuarioDTO.getRoleId()).ifPresent(usuario::setRole);
        }

        Usuario updatedUsuario = usuarioRepository.save(usuario);
        return convertToDto(updatedUsuario);
    }

    public void deleteUser(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    public void activateUser(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        usuario.setActivo(true);
        usuarioRepository.save(usuario);
    }

    public boolean validateCredentials(String username, String password) {
        Optional<Usuario> usuario = usuarioRepository.findByUsername(username);
        return usuario.isPresent() && 
               usuario.get().getActivo() && 
               passwordEncoder.matches(password, usuario.get().getPassword());
    }

    public void changePassword(Long id, String currentPassword, String newPassword) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        if (!passwordEncoder.matches(currentPassword, usuario.getPassword())) {
            throw new IllegalArgumentException("Contraseña actual incorrecta");
        }

        usuario.setPassword(passwordEncoder.encode(newPassword));
        usuarioRepository.save(usuario);
    }

    public Long countActiveUsersByType(String tipoUsuario) {
        return usuarioRepository.countActiveUsersByType(tipoUsuario);
    }

    private UsuarioDTO convertToDto(Usuario usuario) {
        UsuarioDTO dto = modelMapper.map(usuario, UsuarioDTO.class);
        dto.setTipoUsuario(usuario.getTipoUsuario());
        if (usuario.getRole() != null) {
            dto.setRoleId(usuario.getRole().getId());
        }
        return dto;
    }

    private Usuario convertToEntity(UsuarioDTO usuarioDTO) {
        Usuario usuario = modelMapper.map(usuarioDTO, Usuario.class);
        if (usuarioDTO.getTipoUsuario() != null) {
            usuario.setTipoUsuario(usuarioDTO.getTipoUsuario());
        }
        return usuario;
    }
}