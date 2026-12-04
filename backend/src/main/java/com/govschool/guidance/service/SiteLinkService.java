package com.govschool.guidance.service;

import com.govschool.guidance.dto.SiteLinkRequest;
import com.govschool.guidance.entity.SiteLink;
import com.govschool.guidance.exception.ResourceNotFoundException;
import com.govschool.guidance.repository.SiteLinkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class SiteLinkService {
    private final SiteLinkRepository repo;
    public SiteLinkService(SiteLinkRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public List<SiteLink> findActive() { return repo.findByActiveTrueOrderByIdAsc(); }

    @Transactional(readOnly = true)
    public List<SiteLink> findAll() { return repo.findAllByOrderByIdAsc(); }

    @Transactional
    public SiteLink create(SiteLinkRequest r) { return repo.save(apply(new SiteLink(), r)); }

    @Transactional
    public SiteLink update(Long id, SiteLinkRequest r) {
        SiteLink s = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Link not found: " + id));
        return repo.save(apply(s, r));
    }

    private SiteLink apply(SiteLink s, SiteLinkRequest r) {
        s.setLinkKey(r.linkKey().trim());
        s.setLabel(r.label().trim());
        s.setUrl(r.url().trim());
        s.setActive(r.active() == null || r.active());
        return s;
    }
}
