package com.veterinaria.configuration;

import com.veterinaria.model.Roles;
import com.veterinaria.repository.RolesRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RoleDataInitializer implements CommandLineRunner {

    private final RolesRepository rolesRepository;

    public RoleDataInitializer(RolesRepository rolesRepository) {
        this.rolesRepository = rolesRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        List<Roles> roles = rolesRepository.findAll();
        if (roles.isEmpty()) {
            Roles cliente = new Roles();
            cliente.setName("CLIENTE");
            rolesRepository.save(cliente);

            Roles vet = new Roles();
            vet.setName("VETERINARIO");
            rolesRepository.save(vet);

            Roles admin = new Roles();
            admin.setName("ADMIN");
            rolesRepository.save(admin);
        }
    }
}
