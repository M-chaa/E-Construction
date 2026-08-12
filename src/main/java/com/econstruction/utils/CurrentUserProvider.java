package com.econstruction.utils;

import com.econstruction.constants.MessageKeys;
import com.econstruction.entity.User;
import com.econstruction.exception.UnauthorizedException;
import com.econstruction.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {

    public User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails details)) {
            throw new UnauthorizedException(MessageKeys.AUTHENTICATED_USER_NOT_FOUND);
        }
        return details.user();
    }
}
