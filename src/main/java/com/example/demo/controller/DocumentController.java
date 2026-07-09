package com.example.demo.controller;

import com.example.demo.dto.DocumentRequestDto;
import com.example.demo.dto.DocumentResponseDto;
import com.example.demo.service.DocumentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping
    public ResponseEntity<List<DocumentResponseDto>> getDocuments(@RequestParam(required = false) Long workspaceId) {
        return ResponseEntity.ok(documentService.getDocuments(workspaceId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponseDto> getDocument(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PROJECT_DIRECTOR','CONTENT_CREATOR')")
    public ResponseEntity<DocumentResponseDto> createDocument(@Valid @RequestBody DocumentRequestDto dto, Authentication authentication) {
        return ResponseEntity.status(201).body(documentService.createDocument(dto, authentication.getName()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROJECT_DIRECTOR','CONTENT_CREATOR')")
    public ResponseEntity<DocumentResponseDto> updateDocument(@PathVariable Long id, @Valid @RequestBody DocumentRequestDto dto, Authentication authentication) {
        return ResponseEntity.ok(documentService.updateDocument(id, dto, authentication.getName()));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('CONTENT_CREATOR')")
    public ResponseEntity<DocumentResponseDto> submitDocument(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(documentService.submitForReview(id, authentication.getName()));
    }

    @PostMapping("/{id}/retract")
    @PreAuthorize("hasRole('CONTENT_CREATOR')")
    public ResponseEntity<DocumentResponseDto> retractDocument(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(documentService.retractSubmission(id, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROJECT_DIRECTOR','CONTENT_CREATOR')")
    public ResponseEntity<String> deleteDocument(@PathVariable Long id, Authentication authentication) {
        documentService.deleteDocument(id, authentication.getName());
        return ResponseEntity.ok("Document deleted successfully");
    }

    @PostMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('PROJECT_DIRECTOR','CONTENT_CREATOR')")
    public ResponseEntity<Void> archiveDocument(@PathVariable Long id, Authentication authentication) {
        documentService.archiveDocument(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
