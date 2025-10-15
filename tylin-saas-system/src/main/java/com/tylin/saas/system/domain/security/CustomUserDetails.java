package com.tylin.saas.system.domain.security;

import com.tylin.saas.system.domain.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Spring Security 用户详情实现
 */
public class CustomUserDetails implements UserDetails {

    private final User user;
    private final List<String> roles;
    private final List<String> permissions;

    public CustomUserDetails(User user, List<String> roles, List<String> permissions) {
        this.user = user;
        this.roles = roles;
        this.permissions = permissions;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // 合并角色和权限
        List<GrantedAuthority> authorities = roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());
        
        authorities.addAll(permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList()));
        
        return authorities;
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // 账户未过期
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // 账户未锁定
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // 凭证未过期
    }

    @Override
    public boolean isEnabled() {
        return user.getStatus() == 1; // 根据用户状态判断是否启用
    }

    // 获取用户实体
    public User getUser() {
        return user;
    }

    // 获取用户ID
    public Long getUserId() {
        return user.getId();
    }

    // 获取用户真实姓名
    public String getRealName() {
        return user.getRealName();
    }

    // 获取用户邮箱
    public String getEmail() {
        return user.getEmail();
    }

    // 获取用户手机号
    public String getPhone() {
        return user.getPhone();
    }
}

