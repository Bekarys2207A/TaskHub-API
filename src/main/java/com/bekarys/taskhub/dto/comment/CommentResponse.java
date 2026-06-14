package com.bekarys.taskhub.dto.comment;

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
public class CommentResponse {

    private Long id;
    private String text;

    private Long taskId;
    private String taskTitle;

    private Long authorId;
    private String authorName;
    private String authorEmail;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}