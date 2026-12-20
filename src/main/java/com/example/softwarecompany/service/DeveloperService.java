package com.example.softwarecompany.service;

import com.example.softwarecompany.config.AppProperties;
import com.example.softwarecompany.dto.DeveloperForm;
import com.example.softwarecompany.dto.DeveloperWorkload;
import com.example.softwarecompany.dto.SpecializationSummary;
import com.example.softwarecompany.exception.DuplicateEntityException;
import com.example.softwarecompany.exception.EntityNotFoundException;
import com.example.softwarecompany.exception.InvalidOperationException;
import com.example.softwarecompany.model.Developer;
import com.example.softwarecompany.model.Specialization;
import com.example.softwarecompany.repository.DeveloperRepository;
import com.example.softwarecompany.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DeveloperService {
    private final DeveloperRepository developerRepository;
    private final TaskRepository taskRepository;
    private final AppProperties properties;

    public DeveloperService(DeveloperRepository developerRepository, TaskRepository taskRepository,
                            AppProperties properties) {
        this.developerRepository = developerRepository;
        this.taskRepository = taskRepository;
        this.properties = properties;
    }

    public List<Developer> findAll() {
        return developerRepository.findAll();
    }

    public Developer getById(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Developer", id));
    }

    public List<Developer> search(String query, Specialization specialization, String sort) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return developerRepository.findAll().stream()
                .filter(d -> specialization == null || d.getSpecialization() == specialization)
                .filter(d -> q.isEmpty()
                        || d.getName().toLowerCase(Locale.ROOT).contains(q)
                        || d.getSkills().toLowerCase(Locale.ROOT).contains(q))
                .sorted(comparatorFor(sort))
                .toList();
    }

    public Comparator<Developer> comparatorFor(String sort) {
        if (sort == null || sort.isBlank()) {
            return Developer.BY_RATING;
        }
        return switch (sort.toLowerCase(Locale.ROOT)) {
            case "name" -> Developer.BY_NAME;
            case "rating" -> Developer.BY_RATING;
            case "rate" -> Developer.BY_RATE;
            case "experience" -> Developer.BY_EXPERIENCE;
            case "specialization" -> Developer.BY_SPECIALIZATION_THEN_RATING;
            default -> throw new IllegalArgumentException("Unknown sort: " + sort);
        };
    }

    public List<Developer> topRated(int limit) {
        return developerRepository.findAll().stream().sorted(Developer.BY_RATING).limit(limit).toList();
    }

    public Map<Specialization, Long> countBySpecialization() {
        return developerRepository.countBySpecialization();
    }

    public List<SpecializationSummary> getSpecializationSummaries() {
        List<Developer> all = developerRepository.findAll();
        return Arrays.stream(Specialization.values())
                .map(spec -> {
                    List<Developer> group = all.stream().filter(d -> d.getSpecialization() == spec).toList();
                    BigDecimal minRate = group.stream().map(Developer::getHourlyRate)
                            .min(Comparator.naturalOrder()).orElse(null);
                    return new SpecializationSummary(spec, group.size(), minRate);
                })
                .toList();
    }

    public int getCapacity() {
        return properties.maxActiveTasksPerDeveloper();
    }

    public List<DeveloperWorkload> getWorkloads() {
        Map<Long, Integer> active = taskRepository.countActiveGroupedByDeveloper();
        return developerRepository.findAll().stream()
                .map(d -> new DeveloperWorkload(d, active.getOrDefault(d.getId(), 0), getCapacity()))
                .sorted(Comparator.comparingInt(DeveloperWorkload::activeTasks).reversed()
                        .thenComparing(w -> w.developer().getName()))
                .toList();
    }

    public DeveloperWorkload getWorkload(Long developerId) {
        Developer developer = getById(developerId);
        return new DeveloperWorkload(developer, taskRepository.countActiveByDeveloperId(developerId), getCapacity());
    }

    @Transactional
    public Developer create(DeveloperForm form) {
        ensureEmailIsFree(form.getEmail(), null);
        Developer developer = new Developer(null, form.getName(), form.getEmail(), form.getSpecialization(),
                form.getExperience(), form.getRating(), form.getHourlyRate(), form.getSkills());
        return developerRepository.save(developer);
    }

    @Transactional
    public Developer update(Long id, DeveloperForm form) {
        Developer developer = getById(id);
        ensureEmailIsFree(form.getEmail(), id);
        developer.setName(form.getName());
        developer.setEmail(form.getEmail());
        developer.setSpecialization(form.getSpecialization());
        developer.setExperience(form.getExperience());
        developer.setRating(form.getRating());
        developer.setHourlyRate(form.getHourlyRate());
        developer.setSkills(form.getSkills());
        return developerRepository.save(developer);
    }

    @Transactional
    public void delete(Long id) {
        Developer developer = getById(id);
        int active = taskRepository.countActiveByDeveloperId(id);
        if (active > 0) {
            throw new InvalidOperationException(developer.getName() + " still has " + active
                    + " active task(s). Finish or cancel them before removing the developer.");
        }
        developerRepository.deleteById(id);
    }

    private void ensureEmailIsFree(String email, Long ownId) {
        developerRepository.findByEmail(email.trim())
                .filter(existing -> !existing.getId().equals(ownId))
                .ifPresent(existing -> {
                    throw new DuplicateEntityException("A developer with e-mail " + email + " already exists");
                });
    }
}
