package com.bekarys.taskhub.controller;

import com.bekarys.taskhub.dto.common.PageResponse;
import com.bekarys.taskhub.dto.task.TaskCreateRequest;
import com.bekarys.taskhub.dto.task.TaskPatchRequest;
import com.bekarys.taskhub.dto.task.TaskResponse;
import com.bekarys.taskhub.dto.task.TaskUpdateRequest;
import com.bekarys.taskhub.model.TaskPriority;
import com.bekarys.taskhub.model.TaskStatus;
import com.bekarys.taskhub.model.User;
import com.bekarys.taskhub.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping("/projects/{projectId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(
            @PathVariable Long projectId,
            @Valid @RequestBody TaskCreateRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return taskService.createTask(projectId, request, currentUser);
    }

    @GetMapping("/tasks")
    public PageResponse<TaskResponse> getTasks(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        return taskService.getTasks(
                currentUser,
                status,
                priority,
                projectId,
                assigneeId,
                page,
                size,
                sortBy,
                direction
        );
    }

    @GetMapping("/tasks/{id}")
    public TaskResponse getTaskById(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser
    ) {
        return taskService.getTaskById(id, currentUser);
    }

    @PutMapping("/tasks/{id}")
    public TaskResponse updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskUpdateRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return taskService.updateTask(id, request, currentUser);
    }

    @PatchMapping("/tasks/{id}")
    public TaskResponse patchTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskPatchRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return taskService.patchTask(id, request, currentUser);
    }

    @DeleteMapping("/tasks/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser
    ) {
        taskService.deleteTask(id, currentUser);
    }
}