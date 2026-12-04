package com.govschool.guidance.service;

import com.govschool.guidance.dto.ContactRequest;
import com.govschool.guidance.dto.FeedbackRequest;
import com.govschool.guidance.entity.ContactMessage;
import com.govschool.guidance.entity.Feedback;
import com.govschool.guidance.exception.ResourceNotFoundException;
import com.govschool.guidance.repository.ContactMessageRepository;
import com.govschool.guidance.repository.FeedbackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** Feedback and contact messages sent by visitors. */
@Service
public class MessageService {
    private final FeedbackRepository feedbackRepo;
    private final ContactMessageRepository contactRepo;

    public MessageService(FeedbackRepository feedbackRepo, ContactMessageRepository contactRepo) {
        this.feedbackRepo = feedbackRepo; this.contactRepo = contactRepo;
    }

    @Transactional
    public Feedback saveFeedback(FeedbackRequest r) {
        Feedback f = new Feedback();
        f.setStudentName(r.studentName().trim());
        f.setEmail(StudentService.blankToNull(r.email()));
        f.setMessage(r.message().trim());
        f.setRating(r.rating());
        return feedbackRepo.save(f);
    }

    @Transactional(readOnly = true)
    public List<Feedback> allFeedback() { return feedbackRepo.findAllByOrderByCreatedAtDesc(); }

    @Transactional
    public void deleteFeedback(Long id) {
        if (!feedbackRepo.existsById(id)) throw new ResourceNotFoundException("Feedback not found: " + id);
        feedbackRepo.deleteById(id);
    }

    @Transactional
    public ContactMessage saveContact(ContactRequest r) {
        ContactMessage c = new ContactMessage();
        c.setName(r.name().trim());
        c.setEmail(r.email().trim());
        c.setSubject(r.subject().trim());
        c.setMessage(r.message().trim());
        return contactRepo.save(c);
    }

    @Transactional(readOnly = true)
    public List<ContactMessage> allContacts() { return contactRepo.findAllByOrderByCreatedAtDesc(); }

    @Transactional
    public void deleteContact(Long id) {
        if (!contactRepo.existsById(id)) throw new ResourceNotFoundException("Message not found: " + id);
        contactRepo.deleteById(id);
    }
}
