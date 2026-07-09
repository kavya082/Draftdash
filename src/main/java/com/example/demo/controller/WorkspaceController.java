package com.example.demo.controller;

import com.example.demo.dto.MemberInviteDto;
import com.example.demo.dto.WorkspaceRequestDto;
import com.example.demo.dto.WorkspaceResponseDto;
import com.example.demo.dto.WorkspaceSummaryDto;
import com.example.demo.model.WorkspaceMember;
import com.example.demo.service.WorkspaceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/workspaces")
public class WorkspaceController {
    private final WorkspaceService workspaceService;

    public WorkspaceController(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @GetMapping
    public ResponseEntity<List<WorkspaceResponseDto>> getWorkspaces(Authentication authentication) {
        if (authentication == null || !StringUtils.hasText(authentication.getName())) {
            return ResponseEntity.ok(workspaceService.getAllWorkspaces());
        }
        return ResponseEntity.ok(workspaceService.getMyWorkspaces(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkspaceResponseDto> getWorkspace(@PathVariable Long id) {
        return ResponseEntity.ok(workspaceService.getById(id));
    }

    @GetMapping("/{id}/summary")
    @PreAuthorize("hasAnyRole('PROJECT_DIRECTOR','CONTENT_CREATOR')")
    public ResponseEntity<WorkspaceSummaryDto> getSummary(@PathVariable Long id) {
        return ResponseEntity.ok(workspaceService.getWorkspaceSummary(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PROJECT_DIRECTOR','CONTENT_CREATOR')")
    public ResponseEntity<WorkspaceResponseDto> createWorkspace(@Valid @RequestBody WorkspaceRequestDto dto, Authentication authentication) {
        String username = resolveUsername(authentication);
        return ResponseEntity.status(201).body(workspaceService.createWorkspace(dto, username));
    }

    @PostMapping("/{id}/members")
    @PreAuthorize("hasRole('PROJECT_DIRECTOR')")
    public ResponseEntity<WorkspaceMember> inviteMember(@PathVariable Long id, @Valid @RequestBody MemberInviteDto dto) {
        return ResponseEntity.status(201).body(workspaceService.inviteMember(id, dto));
    }

    @DeleteMapping("/{id}/archive")
    @PreAuthorize("hasRole('PROJECT_DIRECTOR')")
    public ResponseEntity<Void> archiveWorkspace(@PathVariable Long id) {
        workspaceService.archiveWorkspace(id);
        return ResponseEntity.noContent().build();
    }

    private String resolveUsername(Authentication authentication) {
        if (authentication == null || !StringUtils.hasText(authentication.getName())) {
            throw new BadCredentialsException("Authentication required.");
        }
        return authentication.getName();
    }
}
