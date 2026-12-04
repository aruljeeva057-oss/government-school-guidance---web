package com.govschool.guidance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "resources")
@Getter @Setter @NoArgsConstructor
public class Resource {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 200)
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    /** ENTRANCE_PDF, APP, YOUTUBE, INSTAGRAM or OTHER */
    @Column(nullable = false, length = 30)
    private String category;
    /** PDF, APP, YOUTUBE_CHANNEL, INSTAGRAM or LINK */
    @Column(name = "resource_type", nullable = false, length = 30)
    private String resourceType;
    @Column(name = "resource_url", nullable = false, length = 600)
    private String resourceUrl;
    @Column(nullable = false)
    private boolean active = true;

    /** Subjects this resource belongs to (table resource_subjects). */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "resource_subjects", joinColumns = @JoinColumn(name = "resource_id"))
    @Column(name = "subject", nullable = false, length = 30)
    private Set<String> subjects = new HashSet<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() { createdAt = LocalDateTime.now(); updatedAt = createdAt; }
    @PreUpdate
    void onUpdate() { updatedAt = LocalDateTime.now(); }
}
