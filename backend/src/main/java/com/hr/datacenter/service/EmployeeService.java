package com.hr.datacenter.service;

import com.hr.datacenter.common.BizException;
import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.domain.dto.EmployeeImportRequest;
import com.hr.datacenter.domain.dto.EmployeeSaveRequest;
import com.hr.datacenter.domain.entity.Employee;
import com.hr.datacenter.mapper.EmployeeMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EmployeeService {
    private final EmployeeMapper employeeMapper;

    public EmployeeService(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }

    public PageResult<Employee> page(int pageNum, int pageSize, String keyword, String status, Long deptId) {
        int offset = (pageNum - 1) * pageSize;
        List<Employee> records = employeeMapper.page(offset, pageSize, keyword, status, deptId);
        long total = employeeMapper.count(keyword, status, deptId);
        return new PageResult<>(pageNum, pageSize, total, records);
    }

    public Employee save(EmployeeSaveRequest request) {
        Employee employee = new Employee();
        employee.setEmpNo(request.getEmpNo());
        employee.setName(request.getName());
        employee.setDeptId(request.getDeptId());
        employee.setPositionId(request.getPositionId());
        employee.setEmploymentStatus(request.getEmploymentStatus() == null ? "ONBOARD" : request.getEmploymentStatus());
        employee.setHireDate(LocalDate.parse(request.getHireDate()));
        if (request.getId() == null) {
            employeeMapper.insert(employee);
            return employee;
        }
        employee.setId(request.getId());
        int updated = employeeMapper.update(employee);
        if (updated == 0) {
            throw new BizException(40001, "员工不存在");
        }
        return employeeMapper.findById(request.getId());
    }

    public Employee leave(Long employeeId) {
        int updated = employeeMapper.leave(employeeId, LocalDate.now());
        if (updated == 0) {
            throw new BizException(40001, "员工不存在");
        }
        return employeeMapper.findById(employeeId);
    }

    public Map<String, Object> importEmployees(List<EmployeeImportRequest> rows) {
        int success = 0;
        List<Map<String, Object>> failRows = new ArrayList<>();
        if (rows == null) {
            rows = new ArrayList<>();
        }
        for (int i = 0; i < rows.size(); i++) {
            EmployeeImportRequest row = rows.get(i);
            try {
                EmployeeSaveRequest request = new EmployeeSaveRequest();
                request.setEmpNo(row.getEmpNo());
                request.setName(row.getName());
                request.setDeptId(row.getDeptId());
                request.setPositionId(row.getPositionId());
                request.setHireDate(row.getHireDate());
                request.setEmploymentStatus("ONBOARD");
                save(request);
                success++;
            } catch (Exception ex) {
                Map<String, Object> fail = new HashMap<>();
                fail.put("rowNo", i + 1);
                fail.put("empNo", row.getEmpNo());
                fail.put("message", ex.getMessage());
                failRows.add(fail);
            }
        }
        Map<String, Object> data = new HashMap<>();
        data.put("total", rows.size());
        data.put("successCount", success);
        data.put("failCount", rows.size() - success);
        data.put("failRows", failRows);
        return data;
    }
}
