package com.govschool.guidance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "site_links")
@Getter @Setter @NoArgsConstructor
public class SiteLink {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "link_key", nullable = false, unique = true, length = 50)
    private String linkKey;
    @Column(nullable = false, length = 100)
    private String label;
    @Column(nullable = false, length = 600)
    private String url;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist @PreUpdate
    void touch() { updatedAt = LocalDateTime.now(); }
}
