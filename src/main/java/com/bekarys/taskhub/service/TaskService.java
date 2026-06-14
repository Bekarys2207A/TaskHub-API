package com.bekarys.taskhub.service;

import com.bekarys.taskhub.dto.common.PageResponse;
import com.bekarys.taskhub.dto.task.TaskCreateRequest;
import com.bekarys.taskhub.dto.task.TaskPatchRequest;
import com.bekarys.taskhub.dto.task.TaskResponse;
import com.bekarys.taskhub.dto.task.TaskUpdateRequest;
import com.bekarys.taskhub.exception.NotFoundException;
import com.bekarys.taskhub.mapper.TaskMapper;
import com.bekarys.taskhub.model.Project;
import com.bekarys.taskhub.model.Task;
import com.bekarys.taskhub.model.TaskPriority;
import com.bekarys.taskhub.model.TaskStatus;
import com.bekarys.taskhub.model.User;
import com.bekarys.taskhub.model.UserRole;
import com.bekarys.taskhub.repository.ProjectRepository;
import com.bekarys.taskhub.repository.TaskRepository;
import com.bekarys.taskhub.repository.UserRepository;
import com.bekarys.taskhub.util.PaginationUtils;
import com.bekarys.taskhub.util.TextUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;

    @Transactional
    public TaskResponse createTask(Long projectId, TaskCreateRequest request, User currentUser) {
        Project project = getProjectEntityByIdAndAccess(projectId, currentUser);

        User assignee = getAssigneeOrNull(request.getAssigneeId());

        Task task = new Task();
        task.setTitle(TextUtils.normalizeRequired(request.getTitle()));
        task.setDescription(TextUtils.normalizeNullable(request.getDescription()));
        task.setStatus(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO);
        task.setPriority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM);
        task.setDeadline(request.getDeadline());
        task.setProject(project);
        task.setAssignee(assignee);

        Task savedTask = taskRepository.save(task);

        return taskMapper.toResponse(savedTask);
    }

    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> getTasks(
            User currentUser,
            TaskStatus status,
            TaskPriority priority,
            Long projectId,
            Long assigneeId,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, direction);

        Page<Task> taskPage;

        if (currentUser.getRole() == UserRole.ADMIN) {
            taskPage = getTasksForAdmin(status, priority, projectId, assigneeId, pageable);
        } else {
            taskPage = getTasksForUser(currentUser, status, priority, projectId, assigneeId, pageable);
        }

        Page<TaskResponse> responsePage = taskPage.map(taskMapper::toResponse);

        return toPageResponse(responsePage);
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id, User currentUser) {
        Task task = getTaskEntityByIdAndAccess(id, currentUser);

        return taskMapper.toResponse(task);
    }

    @Transactional
    public TaskResponse updateTask(Long id, TaskUpdateRequest request, User currentUser) {
        Task task = getTaskEntityByIdAndAccess(id, currentUser);

        User assignee = getAssigneeOrNull(request.getAssigneeId());

        task.setTitle(TextUtils.normalizeRequired(request.getTitle()));
        task.setDescription(TextUtils.normalizeNullable(request.getDescription()));
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        task.setDeadline(request.getDeadline());
        task.setAssignee(assignee);

        Task savedTask = taskRepository.save(task);

        return taskMapper.toResponse(savedTask);
    }

    @Transactional
    public TaskResponse patchTask(Long id, TaskPatchRequest request, User currentUser) {
        Task task = getTaskEntityByIdAndAccess(id, currentUser);

        if (request.getTitle() != null) {
            task.setTitle(TextUtils.normalizeRequired(request.getTitle()));
        }

        if (request.getDescription() != null) {
            task.setDescription(TextUtils.normalizeNullable(request.getDescription()));
        }

        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }

        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }

        if (request.getDeadline() != null) {
            task.setDeadline(request.getDeadline());
        }

        if (request.getAssigneeId() != null) {
            task.setAssignee(getAssigneeOrNull(request.getAssigneeId()));
        }

        Task savedTask = taskRepository.save(task);

        return taskMapper.toResponse(savedTask);
    }

    @Transactional
    public void deleteTask(Long id, User currentUser) {
        Task task = getTaskEntityByIdAndAccess(id, currentUser);

        taskRepository.delete(task);
    }

    private Project getProjectEntityByIdAndAccess(Long projectId, User currentUser) {
        if (currentUser.getRole() == UserRole.ADMIN) {
            return projectRepository.findById(projectId)
                    .orElseThrow(() -> new NotFoundException("Project not found"));
        }

        return projectRepository.findByIdAndOwner(projectId, currentUser)
                .orElseThrow(() -> new NotFoundException("Project not found"));
    }

    private Task getTaskEntityByIdAndAccess(Long taskId, User currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found"));

        if (currentUser.getRole() == UserRole.ADMIN) {
            return task;
        }

        if (!task.getProject().getOwner().getId().equals(currentUser.getId())) {
            throw new NotFoundException("Task not found");
        }

        return task;
    }

    private User getAssigneeOrNull(Long assigneeId) {
        if (assigneeId == null) {
            return null;
        }

        return userRepository.findById(assigneeId)
                .orElseThrow(() -> new NotFoundException("Assignee not found"));
    }

    private Page<Task> getTasksForAdmin(
            TaskStatus status,
            TaskPriority priority,
            Long projectId,
            Long assigneeId,
            Pageable pageable
    ) {
        if (status != null && priority != null) {
            return taskRepository.findByStatusAndPriority(status, priority, pageable);
        }

        if (status != null) {
            return taskRepository.findByStatus(status, pageable);
        }

        if (priority != null) {
            return taskRepository.findByPriority(priority, pageable);
        }

        if (projectId != null) {
            return taskRepository.findByProjectId(projectId, pageable);
        }

        if (assigneeId != null) {
            return taskRepository.findByAssigneeId(assigneeId, pageable);
        }

        return taskRepository.findAll(pageable);
    }

    private Page<Task> getTasksForUser(
            User currentUser,
            TaskStatus status,
            TaskPriority priority,
            Long projectId,
            Long assigneeId,
            Pageable pageable
    ) {
        if (status != null && priority != null) {
            return taskRepository.findByStatusAndPriorityAndProjectOwner(status, priority, currentUser, pageable);
        }

        if (status != null) {
            return taskRepository.findByStatusAndProjectOwner(status, currentUser, pageable);
        }

        if (priority != null) {
            return taskRepository.findByPriorityAndProjectOwner(priority, currentUser, pageable);
        }

        if (projectId != null) {
            return taskRepository.findByProjectIdAndProjectOwner(projectId, currentUser, pageable);
        }

        if (assigneeId != null) {
            return taskRepository.findByAssigneeIdAndProjectOwner(assigneeId, currentUser, pageable);
        }

        return taskRepository.findByProjectOwner(currentUser, pageable);
    }

    private PageResponse<TaskResponse> toPageResponse(Page<TaskResponse> page) {
        return PageResponse.<TaskResponse>builder()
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