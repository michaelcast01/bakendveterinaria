package com.veterinaria.service;

import com.veterinaria.dto.MascotaDTO;
import com.veterinaria.model.Cliente;
import com.veterinaria.model.Mascota;
import com.veterinaria.repository.ClienteRepository;
import com.veterinaria.repository.MascotaRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class MascotaService {

    @Autowired
    private MascotaRepository mascotaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ModelMapper modelMapper;

    public List<MascotaDTO> findAll() {
        return mascotaRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<MascotaDTO> findActiveMascotas() {
        return mascotaRepository.findByActivoTrue().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<MascotaDTO> findById(Long id) {
        return mascotaRepository.findById(id)
                .map(this::convertToDto);
    }

    public List<MascotaDTO> findByClienteId(Long clienteId) {
        return mascotaRepository.findByClienteIdAndActivoTrue(clienteId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<MascotaDTO> searchMascotas(String searchTerm) {
        return mascotaRepository.searchMascotas(searchTerm).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<MascotaDTO> findByEspecie(String especie) {
        return mascotaRepository.findByEspecieIgnoreCase(especie).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<String> findAllEspecies() {
        return mascotaRepository.findAllEspecies();
    }

    public List<String> findRazasByEspecie(String especie) {
        return mascotaRepository.findRazasByEspecie(especie);
    }

    public MascotaDTO createMascota(MascotaDTO mascotaDTO) {
        Cliente cliente = clienteRepository.findById(mascotaDTO.getClienteId())
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));

        Mascota mascota = convertToEntity(mascotaDTO);
        mascota.setCliente(cliente);
        mascota.setActivo(true);

        Mascota savedMascota = mascotaRepository.save(mascota);
        return convertToDto(savedMascota);
    }

    public MascotaDTO updateMascota(Long id, MascotaDTO mascotaDTO) {
        Mascota mascota = mascotaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mascota no encontrada"));

        // Verificar si se cambió el cliente
        if (!mascota.getCliente().getId().equals(mascotaDTO.getClienteId())) {
            Cliente nuevoCliente = clienteRepository.findById(mascotaDTO.getClienteId())
                    .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));
            mascota.setCliente(nuevoCliente);
        }

        mascota.setNombre(mascotaDTO.getNombre());
        mascota.setEspecie(mascotaDTO.getEspecie());
        mascota.setRaza(mascotaDTO.getRaza());
        if (mascotaDTO.getSexo() != null) {
            mascota.setSexo(Mascota.Sexo.valueOf(mascotaDTO.getSexo()));
        }
        mascota.setFechaNacimiento(mascotaDTO.getFechaNacimiento());
        mascota.setPeso(mascotaDTO.getPeso());
        mascota.setColor(mascotaDTO.getColor());
        mascota.setObservaciones(mascotaDTO.getObservaciones());

        Mascota updatedMascota = mascotaRepository.save(mascota);
        return convertToDto(updatedMascota);
    }

    public void deleteMascota(Long id) {
        Mascota mascota = mascotaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mascota no encontrada"));
        mascota.setActivo(false);
        mascotaRepository.save(mascota);
    }

    public void activateMascota(Long id) {
        Mascota mascota = mascotaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mascota no encontrada"));
        mascota.setActivo(true);
        mascotaRepository.save(mascota);
    }

    public Long countMascotasByClienteId(Long clienteId) {
        return mascotaRepository.countMascotasByClienteId(clienteId);
    }

    public Long countActiveMascotas() {
        return mascotaRepository.countActiveMascotas();
    }

    private MascotaDTO convertToDto(Mascota mascota) {
        MascotaDTO dto = modelMapper.map(mascota, MascotaDTO.class);
        dto.setClienteId(mascota.getCliente().getId());
        dto.setClienteNombre(mascota.getCliente().getNombreCompleto());
        if (mascota.getSexo() != null) {
            dto.setSexo(mascota.getSexo().name());
        }
        
        // Calcular edad si tiene fecha de nacimiento
        if (mascota.getFechaNacimiento() != null) {
            Period period = Period.between(mascota.getFechaNacimiento(), LocalDate.now());
            dto.setEdad(period.getYears());
        }
        
        return dto;
    }

    private Mascota convertToEntity(MascotaDTO mascotaDTO) {
        Mascota mascota = modelMapper.map(mascotaDTO, Mascota.class);
        if (mascotaDTO.getSexo() != null) {
            mascota.setSexo(Mascota.Sexo.valueOf(mascotaDTO.getSexo()));
        }
        return mascota;
    }
}