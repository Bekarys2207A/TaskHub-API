package com.bekarys.taskhub.dto.project;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponse {

    private Long id;
    private String name;
    private String description;

    private Long ownerId;
    private String ownerName;
    private String ownerEmail;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
