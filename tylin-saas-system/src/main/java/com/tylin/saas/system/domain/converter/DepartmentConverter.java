package com.tylin.saas.system.domain.converter;

import cn.hutool.core.bean.BeanUtil;
import com.tylin.saas.system.domain.entity.Department;
import com.tylin.saas.system.domain.param.department.DepartmentCreateParam;
import com.tylin.saas.system.domain.param.department.DepartmentUpdateParam;
import com.tylin.saas.system.domain.result.department.DepartmentDetailResult;
import com.tylin.saas.system.domain.result.department.DepartmentResult;
import com.tylin.saas.system.domain.result.department.DepartmentSimpleResult;

import java.util.List;
import java.util.stream.Collectors;

public class DepartmentConverter {

    // Param -> Entity
    public static Department toEntity(DepartmentCreateParam param) {
        if (param == null) {
            return null;
        }
        Department department = new Department();
        BeanUtil.copyProperties(param, department);
        return department;
    }
    
    public static Department toEntity(DepartmentUpdateParam param) {
        if (param == null) {
            return null;
        }
        Department department = new Department();
        BeanUtil.copyProperties(param, department);
        return department;
    }

    // Entity -> Result
    public static DepartmentResult toResult(Department department) {
        if (department == null) {
            return null;
        }
        DepartmentResult result = new DepartmentResult();
        BeanUtil.copyProperties(department, result);
        return result;
    }
    
    public static DepartmentSimpleResult toSimpleResult(Department department) {
        if (department == null) {
            return null;
        }
        DepartmentSimpleResult result = new DepartmentSimpleResult();
        BeanUtil.copyProperties(department, result);
        return result;
    }
    
    public static DepartmentDetailResult toDetailResult(Department department) {
        if (department == null) {
            return null;
        }
        DepartmentDetailResult result = new DepartmentDetailResult();
        BeanUtil.copyProperties(department, result);
        return result;
    }

    // List转换
    public static List<DepartmentResult> toResultList(List<Department> departments) {
        if (departments == null) {
            return null;
        }
        return departments.stream()
                .map(DepartmentConverter::toResult)
                .collect(Collectors.toList());
    }
    
    public static List<DepartmentSimpleResult> toSimpleResultList(List<Department> departments) {
        if (departments == null) {
            return null;
        }
        return departments.stream()
                .map(DepartmentConverter::toSimpleResult)
                .collect(Collectors.toList());
    }
}
