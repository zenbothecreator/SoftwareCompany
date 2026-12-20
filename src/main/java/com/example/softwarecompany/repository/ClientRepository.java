package com.example.softwarecompany.repository;

import com.example.softwarecompany.model.Client;

import java.util.Optional;

public interface ClientRepository extends CrudRepository<Client, Long> {
    Optional<Client> findByEmail(String email);
}
