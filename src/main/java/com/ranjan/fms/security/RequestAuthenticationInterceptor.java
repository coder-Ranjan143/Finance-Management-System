package com.ranjan.fms.security;

import com.ranjan.fms.exception.ForbiddenException;
import com.ranjan.fms.exception.UnauthorizedException;
import com.ranjan.fms.model.UserAccount;
import com.ranjan.fms.model.UserStatus;
import com.ranjan.fms.repository.UserAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

@Component
public class RequestAuthenticationInterceptor implements HandlerInterceptor {

    private static final String USER_ID_HEADER = "X-User-Id";

    private final UserAccountRepository userAccountRepository;
    private final RequestUserContext requestUserContext;

    public RequestAuthenticationInterceptor(UserAccountRepository userAccountRepository,
                                            RequestUserContext requestUserContext) {
        this.userAccountRepository = userAccountRepository;
        this.requestUserContext = requestUserContext;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        String userIdValue = request.getHeader(USER_ID_HEADER);
        if (userIdValue == null || userIdValue.isBlank()) {
            throw new UnauthorizedException("Missing required header: " + USER_ID_HEADER);
        }

        Long userId;
        try {
            userId = Long.parseLong(userIdValue);
        } catch (NumberFormatException exception) {
            throw new UnauthorizedException("Invalid " + USER_ID_HEADER + " header");
        }

        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User for request header was not found"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ForbiddenException("Inactive users are not allowed to access the API");
        }

        requestUserContext.setCurrentUser(new AuthenticatedUser(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getStatus()
        ));

        RequireRoles requireRoles = handlerMethod.getMethodAnnotation(RequireRoles.class);
        if (requireRoles == null) {
            requireRoles = handlerMethod.getBeanType().getAnnotation(RequireRoles.class);
        }

        if (requireRoles != null && Arrays.stream(requireRoles.value()).noneMatch(role -> role == user.getRole())) {
            throw new ForbiddenException("Your role does not have permission to perform this action");
        }

        return true;
    }
}
