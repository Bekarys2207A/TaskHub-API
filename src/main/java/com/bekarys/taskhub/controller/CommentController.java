package com.bekarys.taskhub.controller;

import com.bekarys.taskhub.dto.comment.CommentCreateRequest;
import com.bekarys.taskhub.dto.comment.CommentResponse;
import com.bekarys.taskhub.dto.comment.CommentUpdateRequest;
import com.bekarys.taskhub.dto.common.PageResponse;
import com.bekarys.taskhub.model.User;
import com.bekarys.taskhub.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/tasks/{taskId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse createComment(
            @PathVariable Long taskId,
            @Valid @RequestBody CommentCreateRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return commentService.createComment(taskId, request, currentUser);
    }

    @GetMapping("/tasks/{taskId}/comments")
    public PageResponse<CommentResponse> getCommentsByTask(
            @PathVariable Long taskId,
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        return commentService.getCommentsByTask(taskId, currentUser, page, size, sortBy, direction);
    }

    @PutMapping("/comments/{id}")
    public CommentResponse updateComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentUpdateRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return commentService.updateComment(id, request, currentUser);
    }

    @DeleteMapping("/comments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser
    ) {
        commentService.deleteComment(id, currentUser);
    }
}