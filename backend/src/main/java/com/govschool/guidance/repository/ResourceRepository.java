package com.govschool.guidance.repository;

import com.govschool.guidance.entity.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ResourceRepository extends JpaRepository<Resource, Long> {
    List<Resource> findByActiveTrueOrderByCategoryAscTitleAsc();
    List<Resource> findAllByOrderByCategoryAscTitleAsc();
    List<Resource> findByActiveTrueAndCategoryOrderByTitleAsc(String category);
    long countByActiveTrue();

    @Query("select distinct r from Resource r join r.subjects s where r.active = true and s = :subject order by r.title")
    List<Resource> findActiveBySubject(@Param("subject") String subject);
}
