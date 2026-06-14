package com.bekarys.taskhub.repository;

import com.bekarys.taskhub.model.Task;
import com.bekarys.taskhub.model.TaskPriority;
import com.bekarys.taskhub.model.TaskStatus;
import com.bekarys.taskhub.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByStatus(TaskStatus status, Pageable pageable);

    Page<Task> findByPriority(TaskPriority priority, Pageable pageable);

    Page<Task> findByProjectId(Long projectId, Pageable pageable);

    Page<Task> findByAssigneeId(Long assigneeId, Pageable pageable);

    Page<Task> findByStatusAndPriority(TaskStatus status, TaskPriority priority, Pageable pageable);

    Page<Task> findByProjectOwner(User owner, Pageable pageable);

    Page<Task> findByStatusAndProjectOwner(TaskStatus status, User owner, Pageable pageable);

    Page<Task> findByPriorityAndProjectOwner(TaskPriority priority, User owner, Pageable pageable);

    Page<Task> findByProjectIdAndProjectOwner(Long projectId, User owner, Pageable pageable);

    Page<Task> findByAssigneeIdAndProjectOwner(Long assigneeId, User owner, Pageable pageable);

    Page<Task> findByStatusAndPriorityAndProjectOwner(
            TaskStatus status,
            TaskPriority priority,
            User owner,
            Pageable pageable
    );
}