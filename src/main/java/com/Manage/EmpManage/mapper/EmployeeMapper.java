package com.Manage.EmpManage.mapper;
import com.Manage.EmpManage.Model.Authority;
import com.Manage.EmpManage.Model.Employee;
import com.Manage.EmpManage.Model.Roles;
import com.Manage.EmpManage.dto.EmployeeDto;
import com.Manage.EmpManage.dto.RegisterEmployeeDto;

import java.util.List;

public class EmployeeMapper {

    public static EmployeeDto toDto(Employee emp) {
        if (emp == null) return null;

        EmployeeDto dto = new EmployeeDto();
        dto.setId(emp.getId());
        dto.setName(emp.getName());
        dto.setEmail(emp.getEmail());
        dto.setAge(emp.getAge());
        dto.setGender(emp.getGender());

        return dto;
    }

    public static Employee fromRegisterDto(RegisterEmployeeDto dto, String encodedPassword) {
        Roles assignedRole = Roles.USER;

        Employee emp = Employee.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(encodedPassword)
                .age(dto.getAge())
                .gender(dto.getGender())
                .build();


        emp.setAuthorities(List.of(Authority.builder().role(assignedRole).build()));

        return emp;
    }
}
