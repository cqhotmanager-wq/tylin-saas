package com.tylin.saas.system.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.spring.service.impl.ServiceImpl;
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

import jakarta.annotation.Resource;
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

    @Resource
    private NoticeUserMapper noticeUserMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserRoleMapper userRoleMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private UserDepartmentMapper userDepartmentMapper;

    @Resource
    private DepartmentMapper departmentMapper;

    @Resource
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
    public Page<NoticeResult> getNoticePage(NoticeQueryParam param, Integer pageNum, Integer pageSize) {
        // 构建查询条件 - 使用 MyBatis-Flex 的 QueryWrapper API
        QueryWrapper queryWrapper = QueryWrapper.create();

        if (StringUtils.hasText(param.getTitle())) {
            queryWrapper.where(Notice::getTitle).like(param.getTitle());
        }
        if (StringUtils.hasText(param.getType())) {
            queryWrapper.and(Notice::getType).eq(param.getType());
        }
        if (param.getLevel() != null) {
            queryWrapper.and(Notice::getLevel).eq(param.getLevel());
        }
        if (StringUtils.hasText(param.getSender())) {
            queryWrapper.and(Notice::getSender).like(param.getSender());
        }
        if (param.getStatus() != null) {
            queryWrapper.and(Notice::getStatus).eq(param.getStatus());
        }
        if (StringUtils.hasText(param.getCreatedAtStart())) {
            queryWrapper.and(Notice::getCreatedAt).ge(param.getCreatedAtStart());
        }
        if (StringUtils.hasText(param.getCreatedAtEnd())) {
            queryWrapper.and(Notice::getCreatedAt).le(param.getCreatedAtEnd());
        }

        // 按创建时间倒序排列
        queryWrapper.orderBy(Notice::getCreatedAt, false);

        // 分页查询 - 使用 MyBatis-Flex 的 page 方法
        Page<Notice> page = new Page<>(pageNum, pageSize);
        Page<Notice> noticePage = this.page(page, queryWrapper);
        // 转换为结果对象
        Page<NoticeResult> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setTotalRow(noticePage.getTotalRow());
        resultPage.setPageNumber(noticePage.getPageNumber());
        resultPage.setPageSize(noticePage.getPageSize());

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
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(NoticeUser::getUserId).eq(userId)
                .and(NoticeUser::getReadStatus).eq(0);

        return noticeUserMapper.selectCountByQuery(queryWrapper);
    }

    @Override
    public Page<NoticeResult> getUserNotices(Long userId, Integer pageNum, Integer pageSize) {
        // 先查询用户关联的公告ID
        QueryWrapper noticeUserWrapper = QueryWrapper.create();
        noticeUserWrapper.where(NoticeUser::getUserId).eq(userId);
        List<NoticeUser> noticeUsers = noticeUserMapper.selectListByQuery(noticeUserWrapper);
        
        if (noticeUsers.isEmpty()) {
            return new Page<>(pageNum, pageSize);
        }

        List<Long> noticeIds = noticeUsers.stream()
                .map(NoticeUser::getNoticeId)
                .collect(Collectors.toList());

        // 查询公告详情
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(Notice::getId).in(noticeIds)
                .and(Notice::getStatus).ne(2) // 排除已删除的公告
                .orderBy(Notice::getCreatedAt, false);

        // 分页查询 - 使用 MyBatis-Flex 的 page 方法
        Page<Notice> page = new Page<>(pageNum, pageSize);
        Page<Notice> noticePage = this.page(page, queryWrapper);

        // 转换为结果对象
        Page<NoticeResult> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setTotalRow(noticePage.getTotalRow());
        resultPage.setPageNumber(noticePage.getPageNumber());
        resultPage.setPageSize(noticePage.getPageSize());

        List<NoticeResult> noticeResults = NoticeConverter.toResultList(noticePage.getRecords());
        resultPage.setRecords(noticeResults);

        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean markNoticeAsRead(Long noticeId, Long userId) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(NoticeUser::getNoticeId).eq(noticeId)
                .and(NoticeUser::getUserId).eq(userId);

        NoticeUser noticeUser = noticeUserMapper.selectOneByQuery(queryWrapper);
        if (noticeUser == null) {
            throw new ServiceException("公告用户关联不存在", HttpStatus.ERROR);
        }

        noticeUser.setReadStatus(1);
        noticeUser.setReadTime(java.time.LocalDateTime.now());
        return noticeUserMapper.update(noticeUser) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean markNoticesAsRead(List<Long> noticeIds, Long userId) {
        if (noticeIds == null || noticeIds.isEmpty()) {
            return true;
        }

        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(NoticeUser::getNoticeId).in(noticeIds)
                .and(NoticeUser::getUserId).eq(userId);

        List<NoticeUser> noticeUsers = noticeUserMapper.selectListByQuery(queryWrapper);
        for (NoticeUser noticeUser : noticeUsers) {
            noticeUser.setReadStatus(1);
            noticeUser.setReadTime(java.time.LocalDateTime.now());
        }

        for (NoticeUser noticeUser : noticeUsers) {
            noticeUserMapper.update(noticeUser);
        }
        return true;
    }

    @Override
    public List<Long> getNoticeReceivers(Long noticeId) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(NoticeUser::getNoticeId).eq(noticeId);

        List<NoticeUser> noticeUsers = noticeUserMapper.selectListByQuery(queryWrapper);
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
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(NoticeUser::getNoticeId).eq(noticeId);
        noticeUserMapper.deleteByQuery(queryWrapper);
    }

    /**
     * 获取公告接收用户数量
     */
    private Long getNoticeReceiverCount(Long noticeId) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(NoticeUser::getNoticeId).eq(noticeId);
        return noticeUserMapper.selectCountByQuery(queryWrapper);
    }

    /**
     * 根据发送范围查询用户ID列表
     *
     * @param scopeType 范围类型(1:全部 2:按角色 3:按组织架构 4:指定用户)
     * @param scopeCodes 范围code集合(JSON格式)
     * @return 用户ID列表
     */
    private List<Long> getUsersByScope(Integer scopeType, String scopeCodes) {
        try {
            // 使用 JDK 21 的 switch 表达式和模式匹配
            return switch (scopeType) {
                case 1 -> getAllUserIds(); // 全部用户
                case 2 -> getUsersByRoleCodes(scopeCodes); // 按角色
                case 3 -> getUsersByDepartmentCodes(scopeCodes); // 按组织架构
                case 4 -> getUsersByIds(scopeCodes); // 指定用户
                default -> new ArrayList<>();
            };
        } catch (Exception e) {
            throw new ServiceException("查询用户失败: " + e.getMessage(), HttpStatus.ERROR);
        }
    }

    /**
     * 获取所有用户ID
     */
    private List<Long> getAllUserIds() {
        QueryWrapper queryWrapper = QueryWrapper.create();
        queryWrapper.where(User::getStatus).eq(1) // 只查询启用状态的用户
                   .select(User::getId);
        List<User> users = userMapper.selectListByQuery(queryWrapper);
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
            QueryWrapper roleWrapper = QueryWrapper.create();
            roleWrapper.where(Role::getRoleCode).in(roleCodes)
                      .and(Role::getStatus).eq(1);
            List<Role> roles = roleMapper.selectListByQuery(roleWrapper);
            
            if (roles.isEmpty()) {
                return new ArrayList<>();
            }

            List<Long> roleIds = roles.stream()
                                     .map(Role::getId)
                                     .collect(Collectors.toList());

            // 根据角色ID查询用户ID
            QueryWrapper userRoleWrapper = QueryWrapper.create();
            userRoleWrapper.where(UserRole::getRoleId).in(roleIds);
            List<UserRole> userRoles = userRoleMapper.selectListByQuery(userRoleWrapper);

            List<Long> userIds = userRoles.stream()
                                          .map(UserRole::getUserId)
                                          .distinct()
                                          .collect(Collectors.toList());

            // 过滤启用状态的用户
            if (!userIds.isEmpty()) {
                QueryWrapper userWrapper = QueryWrapper.create();
                userWrapper.where(User::getId).in(userIds)
                          .and(User::getStatus).eq(1)
                          .select(User::getId);
                List<User> users = userMapper.selectListByQuery(userWrapper);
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
            QueryWrapper departmentWrapper = QueryWrapper.create();
            departmentWrapper.where(Department::getDepartmentCode).in(departmentCodes)
                            .and(Department::getStatus).eq(1);
            List<Department> departments = departmentMapper.selectListByQuery(departmentWrapper);
            
            if (departments.isEmpty()) {
                return new ArrayList<>();
            }

            List<Long> departmentIds = departments.stream()
                                                  .map(Department::getId)
                                                  .collect(Collectors.toList());

            // 根据部门ID查询用户ID
            QueryWrapper userDepartmentWrapper = QueryWrapper.create();
            userDepartmentWrapper.where(UserDepartment::getDepartmentId).in(departmentIds)
                                .and(UserDepartment::getStatus).eq(1);
            List<UserDepartment> userDepartments = userDepartmentMapper.selectListByQuery(userDepartmentWrapper);

            List<Long> userIds = userDepartments.stream()
                                                .map(UserDepartment::getUserId)
                                                .distinct()
                                                .collect(Collectors.toList());

            // 过滤启用状态的用户
            if (!userIds.isEmpty()) {
                QueryWrapper userWrapper = QueryWrapper.create();
                userWrapper.where(User::getId).in(userIds)
                          .and(User::getStatus).eq(1)
                          .select(User::getId);
                List<User> users = userMapper.selectListByQuery(userWrapper);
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
            QueryWrapper userWrapper = QueryWrapper.create();
            userWrapper.where(User::getId).in(userIds)
                      .and(User::getStatus).eq(1)
                      .select(User::getId);
            List<User> users = userMapper.selectListByQuery(userWrapper);
            return users.stream()
                       .map(User::getId)
                       .collect(Collectors.toList());
        } catch (Exception e) {
            throw new ServiceException("解析用户ID失败: " + e.getMessage(), HttpStatus.ERROR);
        }
    }
}
