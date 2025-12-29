package com.tylin.saas.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tylin.common.constant.HttpStatus;
import com.tylin.common.exception.ServiceException;
import com.tylin.saas.system.domain.converter.DepartmentConverter;
import com.tylin.saas.system.domain.entity.Department;
import com.tylin.saas.system.domain.param.department.*;
import com.tylin.saas.system.domain.result.department.DepartmentDetailResult;
import com.tylin.saas.system.domain.result.department.DepartmentResult;
import com.tylin.saas.system.domain.result.department.DepartmentSimpleResult;
import com.tylin.saas.system.mapper.DepartmentMapper;
import com.tylin.saas.system.service.DepartmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 组织架构表 服务实现类
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
@Service
public class DepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements DepartmentService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDepartment(DepartmentCreateParam param) {
        // 检查部门编码是否已存在
        if (existsByDepartmentCode(param.getDepartmentCode())) {
            throw new ServiceException("部门编码已存在", HttpStatus.ERROR);
        }

        // 转换为实体对象
        Department department = DepartmentConverter.toEntity(param);

        // 设置默认值
        if (department.getStatus() == null) {
            department.setStatus(1);
        }
        if (department.getSortOrder() == null) {
            department.setSortOrder(0);
        }
        if (department.getLevel() == null) {
            department.setLevel(1);
        }

        // 计算层级和完整路径
        calculateLevelAndPath(department);

        // 保存部门
        this.save(department);

        return department.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateDepartment(DepartmentUpdateParam param) {
        // 检查部门是否存在
        Department existDepartment = this.getById(param.getId());
        if (existDepartment == null) {
            throw new ServiceException("部门不存在", HttpStatus.ERROR);
        }

        // 检查部门编码是否被其他部门使用
        if (StringUtils.hasText(param.getDepartmentCode()) && 
            !param.getDepartmentCode().equals(existDepartment.getDepartmentCode())) {
            if (existsByDepartmentCode(param.getDepartmentCode(), param.getId())) {
                throw new ServiceException("部门编码已存在", HttpStatus.ERROR);
            }
        }

        // 转换为实体对象
        Department department = DepartmentConverter.toEntity(param);

        // 计算层级和完整路径
        calculateLevelAndPath(department);

        return this.updateById(department);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteDepartment(Long id) {
        // 检查部门是否存在
        Department department = this.getById(id);
        if (department == null) {
            throw new ServiceException("部门不存在", HttpStatus.ERROR);
        }

        // 检查是否有子部门
        LambdaQueryWrapper<Department> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Department::getParentId, id);
        long childCount = this.count(queryWrapper);
        if (childCount > 0) {
            throw new ServiceException("该部门下存在子部门，无法删除", HttpStatus.ERROR);
        }

        // 逻辑删除
        return this.removeById(id);
    }

    @Override
    public DepartmentDetailResult getDepartmentDetail(Long id) {
        Department department = this.getById(id);
        if (department == null) {
            throw new ServiceException("部门不存在", HttpStatus.ERROR);
        }

        return DepartmentConverter.toDetailResult(department);
    }

    @Override
    public IPage<DepartmentResult> getDepartmentPage(DepartmentQueryParam param, Integer pageNum, Integer pageSize) {
        // 构建查询条件
        LambdaQueryWrapper<Department> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(param.getDepartmentName())) {
            queryWrapper.like(Department::getDepartmentName, param.getDepartmentName());
        }
        if (StringUtils.hasText(param.getDepartmentCode())) {
            queryWrapper.like(Department::getDepartmentCode, param.getDepartmentCode());
        }
        if (param.getDepartmentType() != null) {
            queryWrapper.eq(Department::getDepartmentType, param.getDepartmentType());
        }
        if (param.getParentId() != null) {
            queryWrapper.eq(Department::getParentId, param.getParentId());
        }
        if (param.getStatus() != null) {
            queryWrapper.eq(Department::getStatus, param.getStatus());
        }
        if (StringUtils.hasText(param.getCreatedAtStart())) {
            queryWrapper.ge(Department::getCreatedAt, param.getCreatedAtStart());
        }
        if (StringUtils.hasText(param.getCreatedAtEnd())) {
            queryWrapper.le(Department::getCreatedAt, param.getCreatedAtEnd());
        }

        // 按排序和创建时间排序
        queryWrapper.orderByAsc(Department::getSortOrder)
                   .orderByDesc(Department::getCreatedAt);

        // 分页查询 - 使用 MyBatis-Plus 的 page 方法
        Page<Department> page = new Page<>(pageNum, pageSize);
        IPage<Department> departmentPage = this.page(page, queryWrapper);

        // 转换为结果对象
        Page<DepartmentResult> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setTotal(departmentPage.getTotal());
        resultPage.setCurrent(departmentPage.getCurrent());
        resultPage.setSize(departmentPage.getSize());

        List<DepartmentResult> departmentResults = DepartmentConverter.toResultList(departmentPage.getRecords());
        resultPage.setRecords(departmentResults);

        return resultPage;
    }

    @Override
    public List<DepartmentResult> getDepartmentTree() {
        // 查询所有启用的部门
        LambdaQueryWrapper<Department> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Department::getStatus, 1)
                   .orderByAsc(Department::getSortOrder)
                   .orderByAsc(Department::getCreatedAt);
        
        List<Department> allDepartments = this.list(queryWrapper);
        
        // 转换为结果对象
        List<DepartmentResult> allResults = DepartmentConverter.toResultList(allDepartments);
        
        // 构建树形结构
        return buildTree(allResults, null);
    }

    @Override
    public List<DepartmentSimpleResult> getChildrenDepartments(Long parentId) {
        LambdaQueryWrapper<Department> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Department::getParentId, parentId)
                   .eq(Department::getStatus, 1)
                   .orderByAsc(Department::getSortOrder);
        
        List<Department> children = this.list(queryWrapper);
        return DepartmentConverter.toSimpleResultList(children);
    }

    @Override
    public Boolean existsByDepartmentCode(String departmentCode) {
        LambdaQueryWrapper<Department> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Department::getDepartmentCode, departmentCode);
        return this.count(queryWrapper) > 0;
    }

    @Override
    public Boolean existsByDepartmentCode(String departmentCode, Long excludeId) {
        LambdaQueryWrapper<Department> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Department::getDepartmentCode, departmentCode)
                   .ne(Department::getId, excludeId);
        return this.count(queryWrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateDepartmentStatus(DepartmentStatusParam param) {
        Department department = this.getById(param.getId());
        if (department == null) {
            throw new ServiceException("部门不存在", HttpStatus.ERROR);
        }

        department.setStatus(param.getStatus());
        return this.updateById(department);
    }

    @Override
    public List<DepartmentSimpleResult> getAllEnabledDepartments() {
        LambdaQueryWrapper<Department> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Department::getStatus, 1)
                   .orderByAsc(Department::getSortOrder);
        
        List<Department> departments = this.list(queryWrapper);
        return DepartmentConverter.toSimpleResultList(departments);
    }

    /**
     * 计算部门层级和完整路径
     */
    private void calculateLevelAndPath(Department department) {
        if (department.getParentId() == null || department.getParentId() == 0) {
            // 根部门
            department.setLevel(1);
            department.setFullPath("/" + department.getId() + "/");
        } else {
            // 查询父部门
            Department parentDepartment = this.getById(department.getParentId());
            if (parentDepartment != null) {
                department.setLevel(parentDepartment.getLevel() + 1);
                department.setFullPath(parentDepartment.getFullPath() + department.getId() + "/");
            } else {
                // 父部门不存在，设为根部门
                department.setLevel(1);
                department.setFullPath("/" + department.getId() + "/");
            }
        }
    }

    /**
     * 构建树形结构
     */
    private List<DepartmentResult> buildTree(List<DepartmentResult> allDepartments, Long parentId) {
        List<DepartmentResult> tree = new ArrayList<>();
        
        for (DepartmentResult department : allDepartments) {
            if ((parentId == null && department.getParentId() == null) ||
                (parentId != null && parentId.equals(department.getParentId()))) {
                
                // 递归查找子部门
                List<DepartmentResult> children = buildTree(allDepartments, department.getId());
                if (!children.isEmpty()) {
                    department.setChildren(children);
                }
                
                tree.add(department);
            }
        }
        
        return tree;
    }
}
