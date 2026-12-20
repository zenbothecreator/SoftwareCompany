package com.example.softwarecompany.repository;

import com.example.softwarecompany.model.Task;
import com.example.softwarecompany.model.TaskStatus;

import java.util.List;
import java.util.Map;

public interface TaskRepository extends CrudRepository<Task, Long> {
    List<Task> findByProjectId(Long projectId);

    List<Task> findByDeveloperId(Long developerId);

    List<Task> findByStatus(TaskStatus status);

    int countActiveByDeveloperId(Long developerId);

    int countActiveByDeveloperAndProject(Long developerId, Long projectId);

    Map<Long, Integer> countActiveGroupedByDeveloper();

    Map<TaskStatus, Long> countByStatus();
}
