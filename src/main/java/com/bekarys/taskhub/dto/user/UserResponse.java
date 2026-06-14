package com.bekarys.taskhub.dto.user;

import com.bekarys.taskhub.model.UserRole;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private Integer age;
    private UserRole role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
