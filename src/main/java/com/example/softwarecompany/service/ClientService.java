package com.example.softwarecompany.service;

import com.example.softwarecompany.dto.ClientForm;
import com.example.softwarecompany.exception.AuthenticationException;
import com.example.softwarecompany.exception.DuplicateEntityException;
import com.example.softwarecompany.exception.EntityNotFoundException;
import com.example.softwarecompany.exception.InvalidOperationException;
import com.example.softwarecompany.exception.ValidationException;
import com.example.softwarecompany.model.Client;
import com.example.softwarecompany.model.ProjectStatus;
import com.example.softwarecompany.repository.ClientRepository;
import com.example.softwarecompany.repository.ProjectRepository;
import com.example.softwarecompany.security.PasswordHasher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ClientService {
    private static final int MIN_PASSWORD_LENGTH = 6;

    private final ClientRepository clientRepository;
    private final ProjectRepository projectRepository;
    private final PasswordHasher passwordHasher;

    public ClientService(ClientRepository clientRepository, ProjectRepository projectRepository,
                         PasswordHasher passwordHasher) {
        this.clientRepository = clientRepository;
        this.projectRepository = projectRepository;
        this.passwordHasher = passwordHasher;
    }

    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    public Client getById(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Client", id));
    }

    @Transactional
    public Client register(ClientForm form) {
        ensureEmailIsFree(form.getEmail(), null);
        validatePassword(form.getPassword());
        Client client = new Client(null, form.getName(), form.getEmail(), form.getCompany(), form.getPhone());
        client.setPasswordHash(passwordHasher.hash(form.getPassword()));
        return clientRepository.save(client);
    }

    @Transactional
    public Client update(Long id, ClientForm form) {
        Client client = getById(id);
        ensureEmailIsFree(form.getEmail(), id);
        client.setName(form.getName());
        client.setEmail(form.getEmail());
        client.setCompany(form.getCompany());
        client.setPhone(form.getPhone());
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            validatePassword(form.getPassword());
            client.setPasswordHash(passwordHasher.hash(form.getPassword()));
        }
        return clientRepository.save(client);
    }

    @Transactional
    public void delete(Long id) {
        Client client = getById(id);
        boolean hasActive = projectRepository.findByClientId(id).stream()
                .anyMatch(p -> p.getStatus() == ProjectStatus.ACTIVE);
        if (hasActive) {
            throw new InvalidOperationException(client.getDisplayCompany()
                    + " has projects in progress. Complete or cancel them before deleting the client.");
        }
        clientRepository.deleteById(id);
    }

    public Client authenticate(String email, String password) {
        Client client = clientRepository.findByEmail(email == null ? "" : email.trim())
                .orElseThrow(() -> new AuthenticationException("Wrong e-mail or password"));
        if (!passwordHasher.matches(password, client.getPasswordHash())) {
            throw new AuthenticationException("Wrong e-mail or password");
        }
        return client;
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        }
    }

    private void ensureEmailIsFree(String email, Long ownId) {
        clientRepository.findByEmail(email.trim())
                .filter(existing -> !existing.getId().equals(ownId))
                .ifPresent(existing -> {
                    throw new DuplicateEntityException("An account with e-mail " + email + " already exists");
                });
    }
}
