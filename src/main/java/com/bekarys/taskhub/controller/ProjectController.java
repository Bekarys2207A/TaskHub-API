package com.bekarys.taskhub.controller;

import com.bekarys.taskhub.dto.common.PageResponse;
import com.bekarys.taskhub.dto.project.ProjectCreateRequest;
import com.bekarys.taskhub.dto.project.ProjectPatchRequest;
import com.bekarys.taskhub.dto.project.ProjectResponse;
import com.bekarys.taskhub.dto.project.ProjectUpdateRequest;
import com.bekarys.taskhub.model.User;
import com.bekarys.taskhub.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse createProject(
            @Valid @RequestBody ProjectCreateRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return projectService.createProject(request, currentUser);
    }

    @GetMapping
    public PageResponse<ProjectResponse> getProjects(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        return projectService.getProjects(currentUser, page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public ProjectResponse getProjectById(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser
    ) {
        return projectService.getProjectById(id, currentUser);
    }

    @PutMapping("/{id}")
    public ProjectResponse updateProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectUpdateRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return projectService.updateProject(id, request, currentUser);
    }

    @PatchMapping("/{id}")
    public ProjectResponse patchProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectPatchRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return projectService.patchProject(id, request, currentUser);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProject(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser
    ) {
        projectService.deleteProject(id, currentUser);
    }
}