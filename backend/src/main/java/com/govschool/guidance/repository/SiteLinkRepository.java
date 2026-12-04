package com.govschool.guidance.repository;

import com.govschool.guidance.entity.SiteLink;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SiteLinkRepository extends JpaRepository<SiteLink, Long> {
    List<SiteLink> findByActiveTrueOrderByIdAsc();
    List<SiteLink> findAllByOrderByIdAsc();
}
