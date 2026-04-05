package com.ranjan.fms.service;

import com.ranjan.fms.dto.CreateUserRequest;
import com.ranjan.fms.dto.UpdateUserRequest;
import com.ranjan.fms.dto.UserResponse;
import com.ranjan.fms.exception.BadRequestException;
import com.ranjan.fms.exception.NotFoundException;
import com.ranjan.fms.model.Role;
import com.ranjan.fms.model.UserAccount;
import com.ranjan.fms.model.UserStatus;
import com.ranjan.fms.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserAccountRepository userAccountRepository;

    public UserService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public List<UserResponse> getAllUsers() {
        return userAccountRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public UserResponse getUser(Long id) {
        return toResponse(getUserEntity(id));
    }

    public UserResponse createUser(CreateUserRequest request) {
        if (userAccountRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BadRequestException("A user with this email already exists");
        }

        UserAccount user = new UserAccount();
        applyUserChanges(user, request.name(), request.email(), request.role(), request.status());
        return toResponse(userAccountRepository.save(user));
    }

    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        UserAccount user = getUserEntity(id);
        if (userAccountRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new BadRequestException("A user with this email already exists");
        }

        applyUserChanges(user, request.name(), request.email(), request.role(), request.status());
        return toResponse(user);
    }

    public void deleteUser(Long id) {
        userAccountRepository.delete(getUserEntity(id));
    }

    private UserAccount getUserEntity(Long id) {
        return userAccountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    private void applyUserChanges(UserAccount user, String name, String email, Role role, UserStatus status) {
        user.setName(name.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setRole(role);
        user.setStatus(status);
    }

    private UserResponse toResponse(UserAccount user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
