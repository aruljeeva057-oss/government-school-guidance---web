package com.govschool.guidance.service;

import com.govschool.guidance.dto.DashboardStats;
import com.govschool.guidance.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {
    private final StudentRepository students;
    private final ResourceRepository resources;
    private final StudyContentRepository content;
    private final SiteLinkRepository links;
    private final FeedbackRepository feedback;
    private final ContactMessageRepository contacts;

    public DashboardService(StudentRepository students, ResourceRepository resources, StudyContentRepository content,
                            SiteLinkRepository links, FeedbackRepository feedback, ContactMessageRepository contacts) {
        this.students = students; this.resources = resources; this.content = content;
        this.links = links; this.feedback = feedback; this.contacts = contacts;
    }

    @Transactional(readOnly = true)
    public DashboardStats stats() {
        return new DashboardStats(students.count(), resources.count(), resources.countByActiveTrue(),
                content.count(), links.count(), feedback.count(), contacts.count());
    }
}
