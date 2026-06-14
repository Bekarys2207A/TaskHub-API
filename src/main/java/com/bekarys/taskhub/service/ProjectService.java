package com.bekarys.taskhub.service;

import com.bekarys.taskhub.dto.common.PageResponse;
import com.bekarys.taskhub.dto.project.ProjectCreateRequest;
import com.bekarys.taskhub.dto.project.ProjectPatchRequest;
import com.bekarys.taskhub.dto.project.ProjectResponse;
import com.bekarys.taskhub.dto.project.ProjectUpdateRequest;
import com.bekarys.taskhub.exception.NotFoundException;
import com.bekarys.taskhub.mapper.ProjectMapper;
import com.bekarys.taskhub.model.Project;
import com.bekarys.taskhub.model.User;
import com.bekarys.taskhub.model.UserRole;
import com.bekarys.taskhub.repository.ProjectRepository;
import com.bekarys.taskhub.util.PaginationUtils;
import com.bekarys.taskhub.util.TextUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;

    @Transactional
    public ProjectResponse createProject(ProjectCreateRequest request, User currentUser) {
        Project project = new Project();
        project.setName(TextUtils.normalizeRequired(request.getName()));
        project.setDescription(TextUtils.normalizeNullable(request.getDescription()));
        project.setOwner(currentUser);

        Project savedProject = projectRepository.save(project);

        return projectMapper.toResponse(savedProject);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProjectResponse> getProjects(
            User currentUser,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, direction);

        Page<Project> projectPage;

        if (currentUser.getRole() == UserRole.ADMIN) {
            projectPage = projectRepository.findAll(pageable);
        } else {
            projectPage = projectRepository.findAllByOwner(currentUser, pageable);
        }

        Page<ProjectResponse> responsePage = projectPage.map(projectMapper::toResponse);

        return toPageResponse(responsePage);
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id, User currentUser) {
        Project project = getProjectEntityByIdAndAccess(id, currentUser);

        return projectMapper.toResponse(project);
    }

    @Transactional
    public ProjectResponse updateProject(Long id, ProjectUpdateRequest request, User currentUser) {
        Project project = getProjectEntityByIdAndAccess(id, currentUser);

        project.setName(TextUtils.normalizeRequired(request.getName()));
        project.setDescription(TextUtils.normalizeNullable(request.getDescription()));

        Project savedProject = projectRepository.save(project);

        return projectMapper.toResponse(savedProject);
    }

    @Transactional
    public ProjectResponse patchProject(Long id, ProjectPatchRequest request, User currentUser) {
        Project project = getProjectEntityByIdAndAccess(id, currentUser);

        if (request.getName() != null) {
            project.setName(TextUtils.normalizeRequired(request.getName()));
        }

        if (request.getDescription() != null) {
            project.setDescription(TextUtils.normalizeNullable(request.getDescription()));
        }

        Project savedProject = projectRepository.save(project);

        return projectMapper.toResponse(savedProject);
    }

    @Transactional
    public void deleteProject(Long id, User currentUser) {
        Project project = getProjectEntityByIdAndAccess(id, currentUser);

        projectRepository.delete(project);
    }

    private Project getProjectEntityByIdAndAccess(Long id, User currentUser) {
        if (currentUser.getRole() == UserRole.ADMIN) {
            return projectRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Project not found"));
        }

        return projectRepository.findByIdAndOwner(id, currentUser)
                .orElseThrow(() -> new NotFoundException("Project not found"));
    }

    private PageResponse<ProjectResponse> toPageResponse(Page<ProjectResponse> page) {
        return PageResponse.<ProjectResponse>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}