package com.example.softwarecompany.repository;

import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Specialization;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface DeveloperRepository extends CrudRepository<Developer, Long> {
    Optional<Developer> findByEmail(String email);

    List<Developer> findBySpecialization(Specialization specialization);

    List<Developer> findByProjectId(Long projectId);

    Map<Specialization, Long> countBySpecialization();
}
