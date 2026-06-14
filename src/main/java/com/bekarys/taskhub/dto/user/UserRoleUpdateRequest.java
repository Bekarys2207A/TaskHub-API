package com.bekarys.taskhub.dto.user;

import com.bekarys.taskhub.model.UserRole;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRoleUpdateRequest {

    @NotNull(message = "Role is required")
    private UserRole role;
}