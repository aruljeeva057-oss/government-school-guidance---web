package com.govschool.guidance.repository;

import com.govschool.guidance.entity.StudyContent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudyContentRepository extends JpaRepository<StudyContent, Long> {
    List<StudyContent> findByActiveTrueOrderByDisplayOrderAscIdAsc();
    List<StudyContent> findAllByOrderByDisplayOrderAscIdAsc();
}
