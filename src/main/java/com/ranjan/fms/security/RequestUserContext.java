package com.ranjan.fms.security;

import com.ranjan.fms.exception.UnauthorizedException;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

@Component
@RequestScope
public class RequestUserContext {

    private AuthenticatedUser currentUser;

    public void setCurrentUser(AuthenticatedUser currentUser) {
        this.currentUser = currentUser;
    }

    public AuthenticatedUser getCurrentUser() {
        if (currentUser == null) {
            throw new UnauthorizedException("No authenticated user is associated with this request");
        }
        return currentUser;
    }
}
