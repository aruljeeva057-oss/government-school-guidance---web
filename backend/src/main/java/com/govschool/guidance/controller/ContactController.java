package com.govschool.guidance.controller;

import com.govschool.guidance.dto.ApiResponse;
import com.govschool.guidance.dto.ContactRequest;
import com.govschool.guidance.entity.ContactMessage;
import com.govschool.guidance.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class ContactController {
    private final MessageService service;
    public ContactController(MessageService service) { this.service = service; }

    @PostMapping("/api/contact")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Void> submit(@Valid @RequestBody ContactRequest r) {
        service.saveContact(r);
        return ApiResponse.ok("Message sent. Thank you for contacting me!", null);
    }

    @GetMapping("/api/admin/contact")
    public ApiResponse<List<ContactMessage>> all() { return ApiResponse.ok(service.allContacts()); }

    @DeleteMapping("/api/admin/contact/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.deleteContact(id);
        return ApiResponse.ok("Message deleted", null);
    }
}
