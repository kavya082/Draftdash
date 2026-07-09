package com.example.demo.controller;

import com.example.demo.dto.WorkspaceResponseDto;
import com.example.demo.service.WorkspaceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkspaceControllerTest {

    @Mock
    private WorkspaceService workspaceService;

    @InjectMocks
    private WorkspaceController workspaceController;

    @Test
    void getWorkspacesWithoutAuthenticationReturnsAllWorkspaces() {
        when(workspaceService.getAllWorkspaces()).thenReturn(List.of());

        ResponseEntity<List<WorkspaceResponseDto>> response = workspaceController.getWorkspaces(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(0, response.getBody().size());
        verify(workspaceService).getAllWorkspaces();
    }

    @Test
    void createWorkspaceWithoutAuthenticationFailsWithBadCredentials() {
        assertThrows(BadCredentialsException.class,
                () -> workspaceController.createWorkspace(null, null));
    }
}
