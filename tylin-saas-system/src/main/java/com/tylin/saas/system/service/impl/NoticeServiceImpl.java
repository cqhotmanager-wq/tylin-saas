package com.tylin.saas.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tylin.common.constant.HttpStatus;
import com.tylin.common.exception.ServiceException;
import com.tylin.saas.system.domain.converter.NoticeConverter;
import com.tylin.saas.system.domain.entity.Notice;
import com.tylin.saas.system.domain.entity.NoticeUser;
import com.tylin.saas.system.domain.entity.User;
import com.tylin.saas.system.domain.entity.UserRole;
import com.tylin.saas.system.domain.entity.Role;
import com.tylin.saas.system.domain.entity.UserDepartment;
import com.tylin.saas.system.domain.entity.Department;
import com.tylin.saas.system.domain.param.notice.NoticeCreateParam;
import com.tylin.saas.system.domain.param.notice.NoticeQueryParam;
import com.tylin.saas.system.domain.param.notice.NoticeStatusUpdateParam;
import com.tylin.saas.system.domain.param.notice.NoticeUpdateParam;
import com.tylin.saas.system.domain.result.notice.NoticeDetailResult;
import com.tylin.saas.system.domain.result.notice.NoticeResult;
import com.tylin.saas.system.mapper.NoticeMapper;
import com.tylin.saas.system.mapper.NoticeUserMapper;
import com.tylin.saas.system.mapper.UserMapper;
import com.tylin.saas.system.mapper.UserRoleMapper;
import com.tylin.saas.system.mapper.RoleMapper;
import com.tylin.saas.system.mapper.UserDepartmentMapper;
import com.tylin.saas.system.mapper.DepartmentMapper;
import com.tylin.saas.system.service.NoticeService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 系统公告表 服务实现类
 * </p>
 *
 * @author reagan
 * @since 2025-09-12
 */
@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    @Autowired
    private NoticeUserMapper noticeUserMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private UserDepartmentMapper userDepartmentMapper;

    @Autowired
    private DepartmentMapper departmentMapper;

    @Autowired
    private ObjectMapper objectMapper;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createNotice(NoticeCreateParam param) {
        // 转换为实体对象
        Notice notice = NoticeConverter.toEntity(param);

        // 设置默认状态
        notice.setStatus(0);

        // 保存公告
        this.save(notice);

        // 根据发送范围查询用户并创建公告用户关联
        List<Long> userIds = getUsersByScope(param.getScopeType(), param.getScopeCodes());
        if (!userIds.isEmpty()) {
            createNoticeUserRelations(notice.getId(), userIds.toArray(new Long[0]));
        }

        return notice.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateNotice(NoticeUpdateParam param) {
        // 检查公告是否存在
        Notice existNotice = this.getById(param.getId());
        if (existNotice == null) {
            throw new ServiceException("公告不存在", HttpStatus.ERROR);
        }

        // 转换为实体对象
        Notice notice = NoticeConverter.toEntity(param);

        // 更新公告
        Boolean result = this.updateById(notice);

        // 更新公告用户关联
        if (param.getScopeType() != null && param.getScopeCodes() != null) {
            // 删除原有关联
            deleteNoticeUserRelations(param.getId());
            // 根据新的发送范围查询用户并创建新关联
            List<Long> userIds = getUsersByScope(param.getScopeType(), param.getScopeCodes());
            if (!userIds.isEmpty()) {
                createNoticeUserRelations(param.getId(), userIds.toArray(new Long[0]));
            }
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteNotice(Long id) {
        // 检查公告是否存在
        Notice notice = this.getById(id);
        if (notice == null) {
            throw new ServiceException("公告不存在", HttpStatus.ERROR);
        }

        // 删除公告用户关联
        deleteNoticeUserRelations(id);

        // 逻辑删除
        return this.removeById(id);
    }

    @Override
    public NoticeDetailResult getNoticeDetail(Long id) {
        Notice notice = this.getById(id);
        if (notice == null) {
            throw new ServiceException("公告不存在", HttpStatus.ERROR);
        }

        NoticeDetailResult result = NoticeConverter.toDetailResult(notice);
        
        // 设置接收用户数量
        Long receiverCount = getNoticeReceiverCount(id);
        result.setReceiverCount(receiverCount.intValue());

        return result;
    }

    @Override
    public IPage<NoticeResult> getNoticePage(NoticeQueryParam param, Integer pageNum, Integer pageSize) {
        // 构建查询条件
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(param.getTitle())) {
            queryWrapper.like(Notice::getTitle, param.getTitle());
        }
        if (StringUtils.hasText(param.getType())) {
            queryWrapper.eq(Notice::getType, param.getType());
        }
        if (param.getLevel() != null) {
            queryWrapper.eq(Notice::getLevel, param.getLevel());
        }
        if (StringUtils.hasText(param.getSender())) {
            queryWrapper.like(Notice::getSender, param.getSender());
        }
        if (param.getStatus() != null) {
            queryWrapper.eq(Notice::getStatus, param.getStatus());
        }
        if (StringUtils.hasText(param.getCreatedAtStart())) {
            queryWrapper.ge(Notice::getCreatedAt, param.getCreatedAtStart());
        }
        if (StringUtils.hasText(param.getCreatedAtEnd())) {
            queryWrapper.le(Notice::getCreatedAt, param.getCreatedAtEnd());
        }

        // 按创建时间倒序排列
        queryWrapper.orderByDesc(Notice::getCreatedAt);

        // 分页查询
        Page<Notice> page = new Page<>(pageNum, pageSize);
        IPage<Notice> noticePage = this.page(page, queryWrapper);

        // 转换为结果对象
        Page<NoticeResult> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setTotal(noticePage.getTotal());
        resultPage.setPages(noticePage.getPages());
        resultPage.setCurrent(noticePage.getCurrent());
        resultPage.setSize(noticePage.getSize());

        List<NoticeResult> noticeResults = NoticeConverter.toResultList(noticePage.getRecords());
        resultPage.setRecords(noticeResults);

        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateNoticeStatus(NoticeStatusUpdateParam param) {
        Notice notice = this.getById(param.getId());
        if (notice == null) {
            throw new ServiceException("公告不存在", HttpStatus.ERROR);
        }

        notice.setStatus(param.getStatus());
        return this.updateById(notice);
    }

    @Override
    public Long getUnreadNoticeCount(Long userId) {
        LambdaQueryWrapper<NoticeUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(NoticeUser::getUserId, userId)
                .eq(NoticeUser::getReadStatus, 0);

        return noticeUserMapper.selectCount(queryWrapper);
    }

    @Override
    public IPage<NoticeResult> getUserNotices(Long userId, Integer pageNum, Integer pageSize) {
        // 先查询用户关联的公告ID
        LambdaQueryWrapper<NoticeUser> noticeUserWrapper = new LambdaQueryWrapper<>();
        noticeUserWrapper.eq(NoticeUser::getUserId, userId);
        List<NoticeUser> noticeUsers = noticeUserMapper.selectList(noticeUserWrapper);
        
        if (noticeUsers.isEmpty()) {
            return new Page<>(pageNum, pageSize);
        }

        List<Long> noticeIds = noticeUsers.stream()
                .map(NoticeUser::getNoticeId)
                .collect(Collectors.toList());

        // 查询公告详情
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(Notice::getId, noticeIds)
                .ne(Notice::getStatus, 2) // 排除已删除的公告
                .orderByDesc(Notice::getCreatedAt);

        // 分页查询
        Page<Notice> page = new Page<>(pageNum, pageSize);
        IPage<Notice> noticePage = this.page(page, queryWrapper);

        // 转换为结果对象
        Page<NoticeResult> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setTotal(noticePage.getTotal());
        resultPage.setPages(noticePage.getPages());
        resultPage.setCurrent(noticePage.getCurrent());
        resultPage.setSize(noticePage.getSize());

        List<NoticeResult> noticeResults = NoticeConverter.toResultList(noticePage.getRecords());
        resultPage.setRecords(noticeResults);

        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean markNoticeAsRead(Long noticeId, Long userId) {
        LambdaQueryWrapper<NoticeUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(NoticeUser::getNoticeId, noticeId)
                .eq(NoticeUser::getUserId, userId);

        NoticeUser noticeUser = noticeUserMapper.selectOne(queryWrapper);
        if (noticeUser == null) {
            throw new ServiceException("公告用户关联不存在", HttpStatus.ERROR);
        }

        noticeUser.setReadStatus(1);
        noticeUser.setReadTime(java.time.LocalDateTime.now());
        return noticeUserMapper.updateById(noticeUser) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean markNoticesAsRead(List<Long> noticeIds, Long userId) {
        if (noticeIds == null || noticeIds.isEmpty()) {
            return true;
        }

        LambdaQueryWrapper<NoticeUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(NoticeUser::getNoticeId, noticeIds)
                .eq(NoticeUser::getUserId, userId);

        List<NoticeUser> noticeUsers = noticeUserMapper.selectList(queryWrapper);
        for (NoticeUser noticeUser : noticeUsers) {
            noticeUser.setReadStatus(1);
            noticeUser.setReadTime(java.time.LocalDateTime.now());
        }

        for (NoticeUser noticeUser : noticeUsers) {
            noticeUserMapper.updateById(noticeUser);
        }
        return true;
    }

    @Override
    public List<Long> getNoticeReceivers(Long noticeId) {
        LambdaQueryWrapper<NoticeUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(NoticeUser::getNoticeId, noticeId);

        List<NoticeUser> noticeUsers = noticeUserMapper.selectList(queryWrapper);
        return noticeUsers.stream()
                .map(NoticeUser::getUserId)
                .collect(Collectors.toList());
    }

    /**
     * 创建公告用户关联
     */
    private void createNoticeUserRelations(Long noticeId, Long[] userIds) {
        for (Long userId : userIds) {
            NoticeUser noticeUser = new NoticeUser();
            noticeUser.setNoticeId(noticeId);
            noticeUser.setUserId(userId);
            noticeUser.setReadStatus(0);
            noticeUserMapper.insert(noticeUser);
        }
    }

    /**
     * 删除公告用户关联
     */
    private void deleteNoticeUserRelations(Long noticeId) {
        LambdaQueryWrapper<NoticeUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(NoticeUser::getNoticeId, noticeId);
        noticeUserMapper.delete(queryWrapper);
    }

    /**
     * 获取公告接收用户数量
     */
    private Long getNoticeReceiverCount(Long noticeId) {
        LambdaQueryWrapper<NoticeUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(NoticeUser::getNoticeId, noticeId);
        return noticeUserMapper.selectCount(queryWrapper);
    }

    /**
     * 根据发送范围查询用户ID列表
     *
     * @param scopeType 范围类型(1:全部 2:按角色 3:按组织架构 4:指定用户)
     * @param scopeCodes 范围code集合(JSON格式)
     * @return 用户ID列表
     */
    private List<Long> getUsersByScope(Integer scopeType, String scopeCodes) {
        List<Long> userIds = new ArrayList<>();
        
        try {
            switch (scopeType) {
                case 1: // 全部用户
                    userIds = getAllUserIds();
                    break;
                case 2: // 按角色
                    userIds = getUsersByRoleCodes(scopeCodes);
                    break;
                case 3: // 按组织架构
                    userIds = getUsersByDepartmentCodes(scopeCodes);
                    break;
                case 4: // 指定用户
                    userIds = getUsersByIds(scopeCodes);
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            throw new ServiceException("查询用户失败: " + e.getMessage(), HttpStatus.ERROR);
        }
        
        return userIds;
    }

    /**
     * 获取所有用户ID
     */
    private List<Long> getAllUserIds() {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getStatus, 1) // 只查询启用状态的用户
                   .select(User::getId);
        List<User> users = userMapper.selectList(queryWrapper);
        return users.stream()
                   .map(User::getId)
                   .collect(Collectors.toList());
    }

    /**
     * 根据角色编码获取用户ID列表
     */
    private List<Long> getUsersByRoleCodes(String scopeCodes) {
        if (!StringUtils.hasText(scopeCodes)) {
            return new ArrayList<>();
        }

        try {
            List<String> roleCodes = objectMapper.readValue(scopeCodes, new TypeReference<List<String>>() {});
            if (roleCodes.isEmpty()) {
                return new ArrayList<>();
            }

            // 根据角色编码查询角色ID
            LambdaQueryWrapper<Role> roleWrapper = new LambdaQueryWrapper<>();
            roleWrapper.in(Role::getRoleCode, roleCodes)
                      .eq(Role::getStatus, 1);
            List<Role> roles = roleMapper.selectList(roleWrapper);
            
            if (roles.isEmpty()) {
                return new ArrayList<>();
            }

            List<Long> roleIds = roles.stream()
                                     .map(Role::getId)
                                     .collect(Collectors.toList());

            // 根据角色ID查询用户ID
            LambdaQueryWrapper<UserRole> userRoleWrapper = new LambdaQueryWrapper<>();
            userRoleWrapper.in(UserRole::getRoleId, roleIds);
            List<UserRole> userRoles = userRoleMapper.selectList(userRoleWrapper);

            List<Long> userIds = userRoles.stream()
                                          .map(UserRole::getUserId)
                                          .distinct()
                                          .collect(Collectors.toList());

            // 过滤启用状态的用户
            if (!userIds.isEmpty()) {
                LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
                userWrapper.in(User::getId, userIds)
                          .eq(User::getStatus, 1)
                          .select(User::getId);
                List<User> users = userMapper.selectList(userWrapper);
                return users.stream()
                           .map(User::getId)
                           .collect(Collectors.toList());
            }

            return new ArrayList<>();
        } catch (Exception e) {
            throw new ServiceException("解析角色编码失败: " + e.getMessage(), HttpStatus.ERROR);
        }
    }

    /**
     * 根据部门编码获取用户ID列表
     */
    private List<Long> getUsersByDepartmentCodes(String scopeCodes) {
        if (!StringUtils.hasText(scopeCodes)) {
            return new ArrayList<>();
        }

        try {
            List<String> departmentCodes = objectMapper.readValue(scopeCodes, new TypeReference<List<String>>() {});
            if (departmentCodes.isEmpty()) {
                return new ArrayList<>();
            }

            // 根据部门编码查询部门ID
            LambdaQueryWrapper<Department> departmentWrapper = new LambdaQueryWrapper<>();
            departmentWrapper.in(Department::getDepartmentCode, departmentCodes)
                            .eq(Department::getStatus, 1);
            List<Department> departments = departmentMapper.selectList(departmentWrapper);
            
            if (departments.isEmpty()) {
                return new ArrayList<>();
            }

            List<Long> departmentIds = departments.stream()
                                                  .map(Department::getId)
                                                  .collect(Collectors.toList());

            // 根据部门ID查询用户ID
            LambdaQueryWrapper<UserDepartment> userDepartmentWrapper = new LambdaQueryWrapper<>();
            userDepartmentWrapper.in(UserDepartment::getDepartmentId, departmentIds)
                                .eq(UserDepartment::getStatus, 1);
            List<UserDepartment> userDepartments = userDepartmentMapper.selectList(userDepartmentWrapper);

            List<Long> userIds = userDepartments.stream()
                                                .map(UserDepartment::getUserId)
                                                .distinct()
                                                .collect(Collectors.toList());

            // 过滤启用状态的用户
            if (!userIds.isEmpty()) {
                LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
                userWrapper.in(User::getId, userIds)
                          .eq(User::getStatus, 1)
                          .select(User::getId);
                List<User> users = userMapper.selectList(userWrapper);
                return users.stream()
                           .map(User::getId)
                           .collect(Collectors.toList());
            }

            return new ArrayList<>();
        } catch (Exception e) {
            throw new ServiceException("解析部门编码失败: " + e.getMessage(), HttpStatus.ERROR);
        }
    }

    /**
     * 根据用户ID获取用户ID列表
     */
    private List<Long> getUsersByIds(String scopeCodes) {
        if (!StringUtils.hasText(scopeCodes)) {
            return new ArrayList<>();
        }

        try {
            List<Long> userIds = objectMapper.readValue(scopeCodes, new TypeReference<List<Long>>() {});
            if (userIds.isEmpty()) {
                return new ArrayList<>();
            }

            // 过滤启用状态的用户
            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.in(User::getId, userIds)
                      .eq(User::getStatus, 1)
                      .select(User::getId);
            List<User> users = userMapper.selectList(userWrapper);
            return users.stream()
                       .map(User::getId)
                       .collect(Collectors.toList());
        } catch (Exception e) {
            throw new ServiceException("解析用户ID失败: " + e.getMessage(), HttpStatus.ERROR);
        }
    }
}
