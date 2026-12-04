package com.govschool.guidance.service;

import com.govschool.guidance.dto.StudyContentRequest;
import com.govschool.guidance.entity.StudyContent;
import com.govschool.guidance.exception.ResourceNotFoundException;
import com.govschool.guidance.repository.StudyContentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class StudyContentService {
    private final StudyContentRepository repo;
    public StudyContentService(StudyContentRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public List<StudyContent> findActive() { return repo.findByActiveTrueOrderByDisplayOrderAscIdAsc(); }

    @Transactional(readOnly = true)
    public List<StudyContent> findAll() { return repo.findAllByOrderByDisplayOrderAscIdAsc(); }

    @Transactional(readOnly = true)
    public StudyContent getActive(Long id) {
        return repo.findById(id).filter(StudyContent::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found: " + id));
    }

    @Transactional
    public StudyContent create(StudyContentRequest r) { return repo.save(apply(new StudyContent(), r)); }

    @Transactional
    public StudyContent update(Long id, StudyContentRequest r) {
        StudyContent s = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found: " + id));
        return repo.save(apply(s, r));
    }

    private StudyContent apply(StudyContent s, StudyContentRequest r) {
        s.setSectionTitle(r.sectionTitle().trim());
        s.setContent(r.content().trim());
        s.setDisplayOrder(r.displayOrder() == null ? 0 : r.displayOrder());
        s.setActive(r.active() == null || r.active());
        return s;
    }
}
