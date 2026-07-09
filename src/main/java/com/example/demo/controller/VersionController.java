package com.example.demo.controller;

import com.example.demo.dto.VersionCompareDto;
import com.example.demo.dto.VersionRequestDto;
import com.example.demo.dto.VersionResponseDto;
import com.example.demo.service.VersionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/versions")
public class VersionController {
    private final VersionService versionService;

    public VersionController(VersionService versionService) {
        this.versionService = versionService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PROJECT_DIRECTOR','CONTENT_CREATOR')")
    public ResponseEntity<VersionResponseDto> saveVersion(@Valid @RequestBody VersionRequestDto dto, Authentication authentication) {
        return ResponseEntity.status(201).body(versionService.saveDraftVersion(dto, authentication.getName()));
    }

    @GetMapping("/document/{docId}")
    public ResponseEntity<List<VersionResponseDto>> versionHistory(@PathVariable Long docId) {
        return ResponseEntity.ok(versionService.getVersionHistory(docId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VersionResponseDto> versionById(@PathVariable Long id) {
        return ResponseEntity.ok(versionService.getVersionById(id));
    }

    @GetMapping("/compare")
    public ResponseEntity<VersionCompareDto> compareVersions(@RequestParam Long docId,
                                                             @RequestParam int v1,
                                                             @RequestParam int v2) {
        return ResponseEntity.ok(versionService.compareVersions(docId, v1, v2));
    }
}
