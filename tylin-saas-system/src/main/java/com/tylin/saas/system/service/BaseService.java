package com.tylin.saas.system.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

public interface BaseService {

    public default String getCurrentUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getName();
    }
}
