package com.example.demo.service;

import com.example.demo.dto.WorkspaceRequestDto;
import com.example.demo.dto.WorkspaceResponseDto;
import com.example.demo.dto.WorkspaceSummaryDto;
import com.example.demo.dto.MemberInviteDto;
import com.example.demo.exception.BusinessValidationException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkspaceService {
    private final WorkspaceRepository workspaceRepository;
    private final SystemUserRepository userRepository;
    private final WorkspaceMemberRepository memberRepository;
    private final DocumentRepository documentRepository;
    private final ReviewCycleRepository reviewCycleRepository;

    public WorkspaceService(WorkspaceRepository workspaceRepository,
                            SystemUserRepository userRepository,
                            WorkspaceMemberRepository memberRepository,
                            DocumentRepository documentRepository,
                            ReviewCycleRepository reviewCycleRepository) {
        this.workspaceRepository = workspaceRepository;
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
        this.documentRepository = documentRepository;
        this.reviewCycleRepository = reviewCycleRepository;
    }

    public List<WorkspaceResponseDto> getAllWorkspaces() {
        return workspaceRepository.findAll().stream().map(this::toResponseDto).collect(Collectors.toList());
    }

    public List<WorkspaceResponseDto> getMyWorkspaces(String username) {
        SystemUser user = findUserByUsername(username);
        List<WorkspaceMember> memberships = memberRepository.findByUser(user);
        return memberships.stream()
                .map(WorkspaceMember::getWorkspace)
                .distinct()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public WorkspaceResponseDto createWorkspace(WorkspaceRequestDto dto, String username) {
        SystemUser owner = findUserByUsername(username);
        Workspace workspace = Workspace.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .capacityLimit(dto.getCapacityLimit())
                .owner(owner)
                .status(WorkspaceStatus.ACTIVE)
                .build();
        workspaceRepository.save(workspace);

        WorkspaceMember member = WorkspaceMember.builder()
                .workspace(workspace)
                .user(owner)
                .memberRole(MemberRole.CREATOR)
                .build();
        memberRepository.save(member);

        return toResponseDto(workspace);
    }

    @Transactional
    public WorkspaceMember inviteMember(Long workspaceId, MemberInviteDto dto) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found."));
        if (workspace.getStatus() != WorkspaceStatus.ACTIVE) {
            throw new BusinessValidationException("Workspace is not active.");
        }

        SystemUser user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (memberRepository.existsByWorkspaceAndUser(workspace, user)) {
            throw new BusinessValidationException("User is already a member of this workspace.");
        }
        if (memberRepository.countByWorkspace(workspace) >= workspace.getCapacityLimit()) {
            throw new BusinessValidationException("Workspace capacity limit has been reached.");
        }

        WorkspaceMember member = WorkspaceMember.builder()
                .workspace(workspace)
                .user(user)
                .memberRole(dto.getMemberRole())
                .build();
        return memberRepository.save(member);
    }

    @Transactional
    public void archiveWorkspace(Long workspaceId) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found."));

        List<Document> documents = documentRepository.findByWorkspace(workspace);
        boolean hasOpenReview = reviewCycleRepository.findByDecisionOrderByOpenedAtDesc(ReviewDecision.PENDING).stream()
                .map(ReviewCycle::getVersion)
                .map(DocumentVersion::getDocument)
                .anyMatch(doc -> doc.getWorkspace().getId().equals(workspace.getId()));
        if (hasOpenReview) {
            throw new BusinessValidationException("Cannot archive workspace with open review cycles.");
        }

        workspace.setStatus(WorkspaceStatus.ARCHIVED);
        workspaceRepository.save(workspace);
        documents.stream()
                .filter(doc -> doc.getCurrentStatus() == DocumentStatus.DRAFT)
                .forEach(doc -> {
                    doc.setCurrentStatus(DocumentStatus.ARCHIVED);
                    documentRepository.save(doc);
                });
    }

    public WorkspaceSummaryDto getWorkspaceSummary(Long workspaceId) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found."));
        long memberCount = memberRepository.countByWorkspace(workspace);
        List<Document> documents = documentRepository.findByWorkspace(workspace);
        long draftCount = documents.stream().filter(d -> d.getCurrentStatus() == DocumentStatus.DRAFT).count();
        long inReviewCount = documents.stream().filter(d -> d.getCurrentStatus() == DocumentStatus.IN_REVIEW).count();
        long approvedCount = documents.stream().filter(d -> d.getCurrentStatus() == DocumentStatus.APPROVED).count();
        long rejectedCount = documents.stream().filter(d -> d.getCurrentStatus() == DocumentStatus.REJECTED).count();
        long archivedCount = documents.stream().filter(d -> d.getCurrentStatus() == DocumentStatus.ARCHIVED).count();

        return WorkspaceSummaryDto.builder()
                .workspaceId(workspace.getId())
                .name(workspace.getName())
                .memberCount(memberCount)
                .totalDocuments(documents.size())
                .draftCount(draftCount)
                .inReviewCount(inReviewCount)
                .approvedCount(approvedCount)
                .rejectedCount(rejectedCount)
                .archivedCount(archivedCount)
                .build();
    }

    public WorkspaceResponseDto getById(Long id) {
        Workspace workspace = workspaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workspace not found."));
        return toResponseDto(workspace);
    }

    private SystemUser findUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private WorkspaceResponseDto toResponseDto(Workspace workspace) {
        return WorkspaceResponseDto.builder()
                .id(workspace.getId())
                .name(workspace.getName())
                .description(workspace.getDescription())
                .capacityLimit(workspace.getCapacityLimit())
                .status(workspace.getStatus())
                .ownerUsername(workspace.getOwner().getUsername())
                .createdAt(workspace.getCreatedAt())
                .build();
    }
}
