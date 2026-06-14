package com.bekarys.taskhub.dto.task;

import com.bekarys.taskhub.model.TaskPriority;
import com.bekarys.taskhub.model.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {

    private Long id;
    private String title;
    private String description;

    private TaskStatus status;
    private TaskPriority priority;
    private LocalDateTime deadline;

    private Long projectId;
    private String projectName;

    private Long assigneeId;
    private String assigneeName;
    private String assigneeEmail;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}