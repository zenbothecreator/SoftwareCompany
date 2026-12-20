package com.example.softwarecompany.repository;

import com.example.softwarecompany.model.Project;
import com.example.softwarecompany.model.ProjectStatus;

import java.util.List;
import java.util.Map;

public interface ProjectRepository extends CrudRepository<Project, Long> {
    List<Project> findByClientId(Long clientId);

    List<Project> findByStatus(ProjectStatus status);

    List<Project> findByDeveloperId(Long developerId);

    void addMember(Long projectId, Long developerId);

    void removeMember(Long projectId, Long developerId);

    Map<ProjectStatus, Long> countByStatus();
}
