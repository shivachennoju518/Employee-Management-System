package com.Manage.EmpManage.Service;

import com.Manage.EmpManage.dto.EmployeeDto;
import com.Manage.EmpManage.dto.RegisterEmployeeDto;

import java.util.List;


public interface IEmployeeService {
    void create(RegisterEmployeeDto dto);

   List<EmployeeDto> getAll();
//    Employee getById(Long id);
//    Employee update(Long id,EmployeeDto dto);
//    void deleteById(Long id);



}
