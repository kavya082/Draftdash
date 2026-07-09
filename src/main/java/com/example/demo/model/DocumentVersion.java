package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "document_versions", uniqueConstraints = @UniqueConstraint(columnNames = {"document_id", "version_number"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentVersion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @Column(name = "version_number", nullable = false)
    private int versionNumber;

    @Column(name = "content_delta", columnDefinition = "LONGTEXT", nullable = false)
    private String contentDelta;

    @Column(name = "commit_message", length = 500)
    private String commitMessage;

    @Enumerated(EnumType.STRING)
    @Column(name = "version_status", nullable = false, length = 50)
    @Builder.Default
    private VersionStatus versionStatus = VersionStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private SystemUser author;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
