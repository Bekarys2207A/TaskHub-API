package com.bekarys.taskhub.mapper;

import com.bekarys.taskhub.dto.comment.CommentResponse;
import com.bekarys.taskhub.model.Comment;
import com.bekarys.taskhub.model.User;
import org.springframework.stereotype.Component;

@Component
public class CommentMapper {

    public CommentResponse toResponse(Comment comment) {
        if (comment == null) {
            return null;
        }

        User author = comment.getAuthor();

        return CommentResponse.builder()
                .id(comment.getId())
                .text(comment.getText())
                .taskId(comment.getTask().getId())
                .taskTitle(comment.getTask().getTitle())
                .authorId(author.getId())
                .authorName(author.getName())
                .authorEmail(author.getEmail())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }
}