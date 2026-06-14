package com.bekarys.taskhub.service;

import com.bekarys.taskhub.dto.comment.CommentCreateRequest;
import com.bekarys.taskhub.dto.comment.CommentResponse;
import com.bekarys.taskhub.dto.comment.CommentUpdateRequest;
import com.bekarys.taskhub.dto.common.PageResponse;
import com.bekarys.taskhub.exception.ForbiddenException;
import com.bekarys.taskhub.exception.NotFoundException;
import com.bekarys.taskhub.mapper.CommentMapper;
import com.bekarys.taskhub.model.Comment;
import com.bekarys.taskhub.model.Task;
import com.bekarys.taskhub.model.User;
import com.bekarys.taskhub.model.UserRole;
import com.bekarys.taskhub.repository.CommentRepository;
import com.bekarys.taskhub.repository.TaskRepository;
import com.bekarys.taskhub.util.PaginationUtils;
import com.bekarys.taskhub.util.TextUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final CommentMapper commentMapper;

    @Transactional
    public CommentResponse createComment(Long taskId, CommentCreateRequest request, User currentUser) {
        Task task = getTaskEntityByIdAndAccess(taskId, currentUser);

        Comment comment = new Comment();
        comment.setText(TextUtils.normalizeRequired(request.getText()));
        comment.setTask(task);
        comment.setAuthor(currentUser);

        Comment savedComment = commentRepository.save(comment);

        return commentMapper.toResponse(savedComment);
    }

    @Transactional(readOnly = true)
    public PageResponse<CommentResponse> getCommentsByTask(
            Long taskId,
            User currentUser,
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Task task = getTaskEntityByIdAndAccess(taskId, currentUser);

        Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, direction);

        Page<Comment> commentPage = commentRepository.findByTask(task, pageable);

        Page<CommentResponse> responsePage = commentPage.map(commentMapper::toResponse);

        return toPageResponse(responsePage);
    }

    @Transactional
    public CommentResponse updateComment(Long commentId, CommentUpdateRequest request, User currentUser) {
        Comment comment = getCommentEntityByIdAndAccess(commentId, currentUser);

        if (!comment.getAuthor().getId().equals(currentUser.getId()) && currentUser.getRole() != UserRole.ADMIN) {
            throw new ForbiddenException("You can update only your own comment");
        }

        comment.setText(TextUtils.normalizeRequired(request.getText()));

        Comment savedComment = commentRepository.save(comment);

        return commentMapper.toResponse(savedComment);
    }

    @Transactional
    public void deleteComment(Long commentId, User currentUser) {
        Comment comment = getCommentEntityByIdAndAccess(commentId, currentUser);

        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN;
        boolean isAuthor = comment.getAuthor().getId().equals(currentUser.getId());
        boolean isProjectOwner = comment.getTask()
                .getProject()
                .getOwner()
                .getId()
                .equals(currentUser.getId());

        if (!isAdmin && !isAuthor && !isProjectOwner) {
            throw new ForbiddenException("You do not have permission to delete this comment");
        }

        commentRepository.delete(comment);
    }

    private Task getTaskEntityByIdAndAccess(Long taskId, User currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found"));

        if (currentUser.getRole() == UserRole.ADMIN) {
            return task;
        }

        Long projectOwnerId = task.getProject().getOwner().getId();

        if (!projectOwnerId.equals(currentUser.getId())) {
            throw new NotFoundException("Task not found");
        }

        return task;
    }

    private Comment getCommentEntityByIdAndAccess(Long commentId, User currentUser) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Comment not found"));

        if (currentUser.getRole() == UserRole.ADMIN) {
            return comment;
        }

        Long projectOwnerId = comment.getTask().getProject().getOwner().getId();
        Long authorId = comment.getAuthor().getId();

        boolean isProjectOwner = projectOwnerId.equals(currentUser.getId());
        boolean isAuthor = authorId.equals(currentUser.getId());

        if (!isProjectOwner && !isAuthor) {
            throw new NotFoundException("Comment not found");
        }

        return comment;
    }

    private PageResponse<CommentResponse> toPageResponse(Page<CommentResponse> page) {
        return PageResponse.<CommentResponse>builder()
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