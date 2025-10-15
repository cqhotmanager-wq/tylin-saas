package com.tylin.saas.system.domain.converter;

import cn.hutool.core.bean.BeanUtil;
import com.tylin.saas.system.domain.entity.User;
import com.tylin.saas.system.domain.param.user.UserCreateParam;
import com.tylin.saas.system.domain.param.user.UserUpdateParam;
import com.tylin.saas.system.domain.result.user.UserDetailResult;
import com.tylin.saas.system.domain.result.user.UserResult;
import com.tylin.saas.system.domain.result.user.UserSimpleResult;

import java.util.List;
import java.util.stream.Collectors;

public class UserConverter {

    // Param -> Entity
    public static User toEntity(UserCreateParam param) {
        if (param == null) {
            return null;
        }
        User user = new User();
        BeanUtil.copyProperties(param, user);
        return user;
    }
    
    public static User toEntity(UserUpdateParam param) {
        if (param == null) {
            return null;
        }
        User user = new User();
        BeanUtil.copyProperties(param, user);
        return user;
    }

    // Entity -> Result
    public static UserResult toResult(User user) {
        if (user == null) {
            return null;
        }
        UserResult result = new UserResult();
        BeanUtil.copyProperties(user, result);
        return result;
    }
    
    public static UserSimpleResult toSimpleResult(User user) {
        if (user == null) {
            return null;
        }
        UserSimpleResult result = new UserSimpleResult();
        BeanUtil.copyProperties(user, result);
        return result;
    }
    
    public static UserDetailResult toDetailResult(User user) {
        if (user == null) {
            return null;
        }
        UserDetailResult result = new UserDetailResult();
        BeanUtil.copyProperties(user, result);
        return result;
    }

    // List转换
    public static List<UserResult> toResultList(List<User> users) {
        if (users == null) {
            return null;
        }
        return users.stream()
                .map(UserConverter::toResult)
                .collect(Collectors.toList());
    }
    

}