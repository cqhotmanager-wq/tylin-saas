package com.tylin.saas.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tylin.saas.system.domain.entity.Department;
import com.tylin.saas.system.domain.param.department.*;
import com.tylin.saas.system.domain.result.department.DepartmentDetailResult;
import com.tylin.saas.system.domain.result.department.DepartmentResult;
import com.tylin.saas.system.domain.result.department.DepartmentSimpleResult;

import java.util.List;

/**
 * <p>
 * 组织架构表 服务类
 * </p>
 *
 * @author reagan
 * @since 2025-01-27
 */
public interface DepartmentService extends IService<Department>, BaseService {

    /**
     * 创建部门
     *
     * @param param 创建部门参数
     * @return 部门ID
     */
    Long createDepartment(DepartmentCreateParam param);

    /**
     * 更新部门
     *
     * @param param 更新部门参数
     * @return 是否成功
     */
    Boolean updateDepartment(DepartmentUpdateParam param);

    /**
     * 删除部门
     *
     * @param id 部门ID
     * @return 是否成功
     */
    Boolean deleteDepartment(Long id);

    /**
     * 根据ID获取部门详情
     *
     * @param id 部门ID
     * @return 部门详情
     */
    DepartmentDetailResult getDepartmentDetail(Long id);

    /**
     * 分页查询部门列表
     *
     * @param param 查询参数
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 部门列表
     */
    IPage<DepartmentResult> getDepartmentPage(DepartmentQueryParam param, Integer pageNum, Integer pageSize);

    /**
     * 获取部门树形结构
     *
     * @return 部门树形列表
     */
    List<DepartmentResult> getDepartmentTree();

    /**
     * 根据父部门ID获取子部门列表
     *
     * @param parentId 父部门ID
     * @return 子部门列表
     */
    List<DepartmentSimpleResult> getChildrenDepartments(Long parentId);

    /**
     * 检查部门编码是否存在
     *
     * @param departmentCode 部门编码
     * @return 是否存在
     */
    Boolean existsByDepartmentCode(String departmentCode);

    /**
     * 检查部门编码是否存在（排除指定ID）
     *
     * @param departmentCode 部门编码
     * @param excludeId 排除的部门ID
     * @return 是否存在
     */
    Boolean existsByDepartmentCode(String departmentCode, Long excludeId);

    /**
     * 启用/禁用部门
     *
     * @param param 修改状态参数
     * @return 是否成功
     */
    Boolean updateDepartmentStatus(DepartmentStatusParam param);

    /**
     * 获取所有启用的部门列表
     *
     * @return 部门列表
     */
    List<DepartmentSimpleResult> getAllEnabledDepartments();
}
