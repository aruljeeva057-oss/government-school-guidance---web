package com.govschool.guidance.service;

import com.govschool.guidance.dto.ResourceRequest;
import com.govschool.guidance.entity.Resource;
import com.govschool.guidance.exception.ResourceNotFoundException;
import com.govschool.guidance.repository.ResourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

@Service
public class ResourceService {
    private final ResourceRepository repo;
    public ResourceService(ResourceRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public List<Resource> findActive() { return repo.findByActiveTrueOrderByCategoryAscTitleAsc(); }

    @Transactional(readOnly = true)
    public List<Resource> findAll() { return repo.findAllByOrderByCategoryAscTitleAsc(); }

    @Transactional(readOnly = true)
    public List<Resource> findByCategory(String category) {
        return repo.findByActiveTrueAndCategoryOrderByTitleAsc(category.toUpperCase(Locale.ROOT));
    }

    @Transactional(readOnly = true)
    public List<Resource> findBySubject(String subject) {
        return repo.findActiveBySubject(subject.toUpperCase(Locale.ROOT));
    }

    @Transactional(readOnly = true)
    public Resource get(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Resource not found: " + id));
    }

    @Transactional
    public Resource create(ResourceRequest r) { return repo.save(apply(new Resource(), r)); }

    @Transactional
    public Resource update(Long id, ResourceRequest r) { return repo.save(apply(get(id), r)); }

    @Transactional
    public void delete(Long id) { repo.delete(get(id)); }

    private Resource apply(Resource e, ResourceRequest r) {
        e.setTitle(r.title().trim());
        e.setDescription(StudentService.blankToNull(r.description()));
        e.setCategory(r.category());
        e.setResourceType(r.resourceType());
        e.setResourceUrl(r.resourceUrl().trim());
        e.setActive(r.active() == null || r.active());
        e.getSubjects().clear();
        if (r.subjects() != null) e.getSubjects().addAll(new HashSet<>(r.subjects()));
        return e;
    }
}
