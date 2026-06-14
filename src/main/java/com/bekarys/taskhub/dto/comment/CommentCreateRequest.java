package com.bekarys.taskhub.dto.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentCreateRequest {

    @NotBlank(message = "Comment text is required")
    @Size(min = 1, max = 5000, message = "Comment text must be between 1 and 5000 characters")
    private String text;
}