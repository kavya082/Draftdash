package com.example.demo.service;

import com.example.demo.dto.VersionCompareDto;
import com.example.demo.dto.VersionRequestDto;
import com.example.demo.dto.VersionResponseDto;
import com.example.demo.exception.BusinessValidationException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.*;
import com.example.demo.repository.DocumentRepository;
import com.example.demo.repository.DocumentVersionRepository;
import com.example.demo.repository.SystemUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VersionService {
    private final DocumentVersionRepository versionRepository;
    private final DocumentRepository documentRepository;
    private final SystemUserRepository userRepository;
    private final AuditLogService auditLogService;

    public VersionService(DocumentVersionRepository versionRepository,
                          DocumentRepository documentRepository,
                          SystemUserRepository userRepository,
                          AuditLogService auditLogService) {
        this.versionRepository = versionRepository;
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public VersionResponseDto saveDraftVersion(VersionRequestDto dto, String username) {
        SystemUser author = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        Document document = documentRepository.findById(dto.getDocumentId())
                .orElseThrow(() -> new ResourceNotFoundException("Document not found."));

        if (document.getCurrentStatus() == DocumentStatus.IN_REVIEW || document.getCurrentStatus() == DocumentStatus.APPROVED || document.getCurrentStatus() == DocumentStatus.ARCHIVED) {
            throw new BusinessValidationException("Cannot save versions for this document status.");
        }

        int nextVersion = versionRepository.findTopByDocumentOrderByVersionNumberDesc(document)
                .map(DocumentVersion::getVersionNumber)
                .orElse(0) + 1;

        DocumentVersion version = DocumentVersion.builder()
                .document(document)
                .versionNumber(nextVersion)
                .contentDelta(dto.getContentDelta())
                .commitMessage(dto.getCommitMessage())
                .versionStatus(VersionStatus.DRAFT)
                .author(author)
                .build();
        versionRepository.save(version);
        document.setLastModifiedBy(author);
        documentRepository.save(document);
        auditLogService.recordAction(author.getId(), AuditActionType.VERSION_SAVED, "Document", document.getId(), "Saved version " + nextVersion + ".");
        return toResponseDto(version);
    }

    public List<VersionResponseDto> getVersionHistory(Long docId) {
        Document document = documentRepository.findById(docId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found."));
        return versionRepository.findByDocumentOrderByVersionNumberDesc(document).stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public VersionResponseDto getVersionById(Long versionId) {
        return versionRepository.findById(versionId)
                .map(this::toResponseDto)
                .orElseThrow(() -> new ResourceNotFoundException("Document version not found."));
    }

    public VersionCompareDto compareVersions(Long docId, int v1, int v2) {
        List<DocumentVersion> versions = versionRepository.findTwoVersions(docId, v1, v2);
        if (versions.size() != 2) {
            throw new ResourceNotFoundException("One or both versions not found.");
        }
        DocumentVersion versionA = versions.stream().filter(v -> v.getVersionNumber() == v1).findFirst().orElse(null);
        DocumentVersion versionB = versions.stream().filter(v -> v.getVersionNumber() == v2).findFirst().orElse(null);
        if (versionA == null || versionB == null) {
            throw new ResourceNotFoundException("One or both versions not found.");
        }

        int wordCountA = countWords(versionA.getContentDelta());
        int wordCountB = countWords(versionB.getContentDelta());
        int delta = Math.abs(wordCountA - wordCountB);
        double changePercentage = wordCountA == 0 ? (wordCountB == 0 ? 0 : 100) : (delta / (double) wordCountA) * 100.0;

        return VersionCompareDto.builder()
                .versionA(toResponseDto(versionA))
                .versionB(toResponseDto(versionB))
                .wordCountA(wordCountA)
                .wordCountB(wordCountB)
                .wordCountDelta(delta)
                .changePercentage(changePercentage)
                .build();
    }

    private VersionResponseDto toResponseDto(DocumentVersion version) {
        return VersionResponseDto.builder()
                .id(version.getId())
                .documentId(version.getDocument().getId())
                .documentTitle(version.getDocument().getTitle())
                .versionNumber(version.getVersionNumber())
                .contentDelta(version.getContentDelta())
                .commitMessage(version.getCommitMessage())
                .versionStatus(version.getVersionStatus())
                .authorUsername(version.getAuthor().getUsername())
                .createdAt(version.getCreatedAt())
                .build();
    }

    private int countWords(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return (int) java.util.Arrays.stream(text.trim().split("\\s+"))
                .filter(part -> !part.isBlank())
                .count();
    }
}
