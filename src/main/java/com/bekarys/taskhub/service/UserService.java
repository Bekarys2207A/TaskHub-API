package com.bekarys.taskhub.service;

import com.bekarys.taskhub.dto.common.PageResponse;
import com.bekarys.taskhub.dto.user.UserResponse;
import com.bekarys.taskhub.dto.user.UserRoleUpdateRequest;
import com.bekarys.taskhub.exception.ConflictException;
import com.bekarys.taskhub.exception.ForbiddenException;
import com.bekarys.taskhub.exception.NotFoundException;
import com.bekarys.taskhub.mapper.UserMapper;
import com.bekarys.taskhub.model.User;
import com.bekarys.taskhub.model.UserRole;
import com.bekarys.taskhub.repository.UserRepository;
import com.bekarys.taskhub.util.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsers(
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, direction);

        Page<UserResponse> responsePage = userRepository.findAll(pageable)
                .map(userMapper::toResponse);

        return toPageResponse(responsePage);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = getUserEntityById(id);

        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse updateUserRole(
            Long id,
            UserRoleUpdateRequest request,
            User currentUser
    ) {
        User targetUser = getUserEntityById(id);

        if (targetUser.getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You cannot change your own role");
        }

        targetUser.setRole(request.getRole());

        User savedUser = userRepository.save(targetUser);

        return userMapper.toResponse(savedUser);
    }

    @Transactional
    public void deleteUser(Long id, User currentUser) {
        User targetUser = getUserEntityById(id);

        if (targetUser.getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You cannot delete yourself");
        }

        if (targetUser.getRole() == UserRole.ADMIN) {
            throw new ConflictException("You cannot delete another admin user");
        }

        userRepository.delete(targetUser);
    }

    private User getUserEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private PageResponse<UserResponse> toPageResponse(Page<UserResponse> page) {
        return PageResponse.<UserResponse>builder()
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