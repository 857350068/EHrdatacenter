package com.hr.datacenter.controller;

import com.hr.datacenter.common.ApiResponse;
import com.hr.datacenter.common.PageResult;
import com.hr.datacenter.domain.dto.EmployeeImportRequest;
import com.hr.datacenter.domain.dto.EmployeeSaveRequest;
import com.hr.datacenter.domain.dto.RegularizationRequest;
import com.hr.datacenter.domain.dto.TransferRequest;
import com.hr.datacenter.domain.entity.Employee;
import com.hr.datacenter.security.SecurityUserUtil;
import com.hr.datacenter.service.ApprovalService;
import com.hr.datacenter.service.EmployeeService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/hr/employee")
@CrossOrigin(origins = "*")
public class EmployeeController {
    private final EmployeeService employeeService;
    private final ApprovalService approvalService;

    public EmployeeController(EmployeeService employeeService, ApprovalService approvalService) {
        this.employeeService = employeeService;
        this.approvalService = approvalService;
    }

    @GetMapping("/page")
    public ApiResponse<PageResult<Employee>> page(@RequestParam(defaultValue = "1") int pageNum,
                                                  @RequestParam(defaultValue = "10") int pageSize,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String employmentStatus,
                                                  @RequestParam(required = false) Long deptId) {
        return ApiResponse.success(employeeService.page(pageNum, pageSize, keyword, employmentStatus, deptId));
    }

    @PostMapping
    public ApiResponse<Employee> create(@Validated @RequestBody EmployeeSaveRequest request) {
        request.setId(null);
        return ApiResponse.success(employeeService.save(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<Employee> update(@PathVariable Long id, @Validated @RequestBody EmployeeSaveRequest request) {
        request.setId(id);
        return ApiResponse.success(employeeService.save(request));
    }

    @PostMapping("/{id}/leave")
    public ApiResponse<Employee> leave(@PathVariable Long id) {
        return ApiResponse.success(employeeService.leave(id));
    }

    @PostMapping("/import")
    public ApiResponse<Map<String, Object>> importEmployees(@RequestBody List<EmployeeImportRequest> rows) {
        return ApiResponse.success(employeeService.importEmployees(rows));
    }

    @PostMapping("/{id}/regularize")
    public ApiResponse<Map<String, Object>> regularize(@PathVariable Long id, @Validated @RequestBody RegularizationRequest request) {
        return ApiResponse.success(approvalService.submitRegularization(id, request.getExpectedDate(), request.getNote(), SecurityUserUtil.currentUsername()));
    }

    @PostMapping("/{id}/transfer")
    public ApiResponse<Map<String, Object>> transfer(@PathVariable Long id, @Validated @RequestBody TransferRequest request) {
        return ApiResponse.success(approvalService.submitTransfer(
                id,
                request.getNewDeptId(),
                request.getNewPositionId(),
                request.getEffectiveDate(),
                request.getReason(),
                SecurityUserUtil.currentUsername()
        ));
    }
}
