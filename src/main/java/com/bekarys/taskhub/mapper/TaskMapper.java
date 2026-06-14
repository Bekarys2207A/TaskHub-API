package com.bekarys.taskhub.mapper;

import com.bekarys.taskhub.dto.task.TaskResponse;
import com.bekarys.taskhub.model.Task;
import com.bekarys.taskhub.model.User;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public TaskResponse toResponse(Task task) {
        if (task == null) {
            return null;
        }

        User assignee = task.getAssignee();

        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .deadline(task.getDeadline())
                .projectId(task.getProject().getId())
                .projectName(task.getProject().getName())
                .assigneeId(assignee != null ? assignee.getId() : null)
                .assigneeName(assignee != null ? assignee.getName() : null)
                .assigneeEmail(assignee != null ? assignee.getEmail() : null)
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}