package com.example.demo.service;

import com.example.demo.dto.DocumentRequestDto;
import com.example.demo.dto.DocumentResponseDto;
import com.example.demo.exception.BusinessValidationException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DocumentService {
    private final DocumentRepository documentRepository;
    private final WorkspaceRepository workspaceRepository;
    private final SystemUserRepository userRepository;
    private final WorkspaceMemberRepository memberRepository;
    private final DocumentVersionRepository versionRepository;
    private final ReviewCycleRepository reviewCycleRepository;
    private final AuditLogService auditLogService;

    public DocumentService(DocumentRepository documentRepository,
                           WorkspaceRepository workspaceRepository,
                           SystemUserRepository userRepository,
                           WorkspaceMemberRepository memberRepository,
                           DocumentVersionRepository versionRepository,
                           ReviewCycleRepository reviewCycleRepository,
                           AuditLogService auditLogService) {
        this.documentRepository = documentRepository;
        this.workspaceRepository = workspaceRepository;
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
        this.versionRepository = versionRepository;
        this.reviewCycleRepository = reviewCycleRepository;
        this.auditLogService = auditLogService;
    }

    public List<DocumentResponseDto> getDocuments(Long workspaceId) {
        List<Document> documents;
        if (workspaceId == null) {
            documents = documentRepository.findAll();
        } else {
            documents = documentRepository.findByWorkspaceId(workspaceId);
        }
        return documents.stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    public DocumentResponseDto getById(Long docId) {
        return toResponseDto(documentRepository.findById(docId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found.")));
    }

    @Transactional
    public DocumentResponseDto createDocument(DocumentRequestDto dto, String username) {
        SystemUser author = findUserByUsername(username);
        Workspace workspace = workspaceRepository.findById(dto.getWorkspaceId())
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found."));
        if (workspace.getStatus() != WorkspaceStatus.ACTIVE) {
            throw new BusinessValidationException("Workspace is archived.");
        }
        if (!memberRepository.existsByWorkspaceAndUser(workspace, author)) {
            throw new BusinessValidationException("User is not a member of the workspace.");
        }
        Document document = Document.builder()
                .title(dto.getTitle())
                .workspace(workspace)
                .createdBy(author)
                .lastModifiedBy(author)
                .currentStatus(DocumentStatus.DRAFT)
                .build();
        documentRepository.save(document);
        auditLogService.recordAction(author.getId(), AuditActionType.DOCUMENT_CREATED, "Document", document.getId(), "Created document " + document.getTitle());
        return toResponseDto(document);
    }

    @Transactional
    public DocumentResponseDto updateDocument(Long docId, DocumentRequestDto dto, String username) {
        Document document = documentRepository.findById(docId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found."));
        SystemUser user = findUserByUsername(username);
        if (!document.getCreatedBy().getId().equals(user.getId())) {
            throw new BusinessValidationException("Only the document creator can update the document.");
        }
        document.setTitle(dto.getTitle());
        document.setLastModifiedBy(user);
        documentRepository.save(document);
        return toResponseDto(document);
    }

    @Transactional
    public DocumentResponseDto submitForReview(Long docId, String username) {
        Document document = documentRepository.findById(docId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found."));
        SystemUser user = findUserByUsername(username);
        if (!document.getCreatedBy().getId().equals(user.getId())) {
            throw new BusinessValidationException("Only the document creator can submit the document.");
        }
        if (document.getCurrentStatus() != DocumentStatus.DRAFT) {
            throw new BusinessValidationException("Document is not in draft status.");
        }
        DocumentVersion version = versionRepository.findTopByDocumentOrderByVersionNumberDesc(document)
                .orElseThrow(() -> new BusinessValidationException("Document has no versions."));
        SystemUser reviewer = userRepository.findByRole(UserRole.QUALITY_REVIEWER).stream().findFirst()
                .orElseThrow(() -> new BusinessValidationException("No quality reviewer available."));

        document.setCurrentStatus(DocumentStatus.IN_REVIEW);
        documentRepository.save(document);
        version.setVersionStatus(VersionStatus.SUBMITTED);
        versionRepository.save(version);
        ReviewCycle reviewCycle = ReviewCycle.builder()
                .version(version)
                .assignedReviewer(reviewer)
                .decision(ReviewDecision.PENDING)
                .build();
        reviewCycleRepository.save(reviewCycle);
        auditLogService.recordAction(user.getId(), AuditActionType.VERSION_SUBMITTED, "Document", document.getId(), "Submitted version " + version.getVersionNumber() + " for review.");
        return toResponseDto(document);
    }

    @Transactional
    public DocumentResponseDto retractSubmission(Long docId, String username) {
        Document document = documentRepository.findById(docId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found."));
        SystemUser user = findUserByUsername(username);
        if (!document.getCreatedBy().getId().equals(user.getId())) {
            throw new BusinessValidationException("Only the document creator can retract the submission.");
        }
        if (document.getCurrentStatus() != DocumentStatus.IN_REVIEW) {
            throw new BusinessValidationException("Document is not in review.");
        }
        DocumentVersion version = versionRepository.findTopByDocumentOrderByVersionNumberDesc(document)
                .orElseThrow(() -> new BusinessValidationException("Document has no versions."));
        ReviewCycle cycle = reviewCycleRepository.findByVersion(version)
                .orElseThrow(() -> new BusinessValidationException("No review cycle found."));
        if (cycle.getDecision() != ReviewDecision.PENDING) {
            throw new BusinessValidationException("Review has already been decided.");
        }
        reviewCycleRepository.delete(cycle);
        document.setCurrentStatus(DocumentStatus.DRAFT);
        documentRepository.save(document);
        version.setVersionStatus(VersionStatus.DRAFT);
        versionRepository.save(version);
        auditLogService.recordAction(user.getId(), AuditActionType.VERSION_RETRACTED, "Document", document.getId(), "Retracted submission for version " + version.getVersionNumber());
        return toResponseDto(document);
    }

    @Transactional
    public void archiveDocument(Long docId, String username) {
        Document document = documentRepository.findById(docId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found."));
        SystemUser user = findUserByUsername(username);
        if (document.getCurrentStatus() != DocumentStatus.APPROVED && document.getCurrentStatus() != DocumentStatus.REJECTED) {
            throw new BusinessValidationException("Only approved or rejected documents can be archived.");
        }
        if (!document.getCreatedBy().getId().equals(user.getId()) && user.getRole() != UserRole.PROJECT_DIRECTOR) {
            throw new BusinessValidationException("Only the document creator or a project director can archive the document.");
        }
        document.setCurrentStatus(DocumentStatus.ARCHIVED);
        documentRepository.save(document);
        auditLogService.recordAction(user.getId(), AuditActionType.DOCUMENT_ARCHIVED, "Document", document.getId(), "Archived document.");
    }

    @Transactional
    public void deleteDocument(Long id, String username) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found."));
        SystemUser user = findUserByUsername(username);
        if (!document.getCreatedBy().getId().equals(user.getId()) && user.getRole() != UserRole.PROJECT_DIRECTOR) {
            throw new BusinessValidationException("Only the document creator or a project director can delete the document.");
        }
        documentRepository.delete(document);
        auditLogService.recordAction(user.getId(), AuditActionType.DOCUMENT_ARCHIVED, "Document", id, "Deleted document.");
    }

    private SystemUser findUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private DocumentResponseDto toResponseDto(Document document) {
        return DocumentResponseDto.builder()
                .id(document.getId())
                .title(document.getTitle())
                .workspaceId(document.getWorkspace().getId())
                .workspaceName(document.getWorkspace().getName())
                .currentStatus(document.getCurrentStatus())
                .createdByUsername(document.getCreatedBy().getUsername())
                .lastModifiedByUsername(document.getLastModifiedBy() != null ? document.getLastModifiedBy().getUsername() : null)
                .createdAt(document.getCreatedAt())
                .updatedAt(document.getUpdatedAt())
                .build();
    }
}
