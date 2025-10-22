package com.veterinaria.service;

import com.veterinaria.dto.ClienteDTO;
import com.veterinaria.model.Cliente;
import com.veterinaria.repository.ClienteRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ModelMapper modelMapper;

    public List<ClienteDTO> findAll() {
        return clienteRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ClienteDTO> findActiveClientes() {
        return clienteRepository.findByActivoTrue().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<ClienteDTO> findById(Long id) {
        return clienteRepository.findById(id)
                .map(this::convertToDto);
    }

    public Optional<ClienteDTO> findByDocumento(String documento) {
        return clienteRepository.findByDocumento(documento)
                .map(this::convertToDto);
    }

    public List<ClienteDTO> searchClientes(String searchTerm) {
        return clienteRepository.searchClientes(searchTerm).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ClienteDTO> findRecentActiveClientes() {
        return clienteRepository.findRecentActiveClientes().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public ClienteDTO createCliente(ClienteDTO clienteDTO) {
        if (clienteDTO.getDocumento() != null && 
            clienteRepository.existsByDocumento(clienteDTO.getDocumento())) {
            throw new IllegalArgumentException("Ya existe un cliente con ese número de documento");
        }

        Cliente cliente = convertToEntity(clienteDTO);
        cliente.setActivo(true);
        Cliente savedCliente = clienteRepository.save(cliente);
        return convertToDto(savedCliente);
    }

    public ClienteDTO updateCliente(Long id, ClienteDTO clienteDTO) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));

        // Verificar si el documento ya existe en otro cliente
        if (clienteDTO.getDocumento() != null && 
            !clienteDTO.getDocumento().equals(cliente.getDocumento()) &&
            clienteRepository.existsByDocumento(clienteDTO.getDocumento())) {
            throw new IllegalArgumentException("Ya existe un cliente with ese número de documento");
        }

        cliente.setNombre(clienteDTO.getNombre());
        cliente.setApellido(clienteDTO.getApellido());
        cliente.setDocumento(clienteDTO.getDocumento());
        cliente.setTelefono(clienteDTO.getTelefono());
        cliente.setEmail(clienteDTO.getEmail());
        cliente.setDireccion(clienteDTO.getDireccion());

        Cliente updatedCliente = clienteRepository.save(cliente);
        return convertToDto(updatedCliente);
    }

    public void deleteCliente(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
        cliente.setActivo(false);
        clienteRepository.save(cliente);
    }

    public void activateCliente(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
        cliente.setActivo(true);
        clienteRepository.save(cliente);
    }

    public Long countActiveClientes() {
        return clienteRepository.countActiveClientes();
    }

    public Optional<ClienteDTO> findByMascotaId(Long mascotaId) {
        return clienteRepository.findByMascotaId(mascotaId)
                .map(this::convertToDto);
    }

    public List<ClienteDTO> findByEmail(String email) {
        return clienteRepository.findByEmailContainingIgnoreCase(email).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<ClienteDTO> findByTelefono(String telefono) {
        return clienteRepository.findByTelefonoContaining(telefono).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private ClienteDTO convertToDto(Cliente cliente) {
        ClienteDTO dto = modelMapper.map(cliente, ClienteDTO.class);
        dto.setTotalMascotas(cliente.getMascotas().size());
        return dto;
    }

    private Cliente convertToEntity(ClienteDTO clienteDTO) {
        return modelMapper.map(clienteDTO, Cliente.class);
    }
}