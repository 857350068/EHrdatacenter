package com.hr.datacenter.mapper;

import com.hr.datacenter.domain.entity.Employee;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface EmployeeMapper {
    @Select("<script>" +
            "select id, emp_no, name, dept_id, position_id, employment_status, hire_date, leave_date " +
            "from hr_employee where deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'> and (name like concat('%', #{keyword}, '%') or emp_no like concat('%', #{keyword}, '%'))</if>" +
            "<if test='status != null and status != \"\"'> and employment_status = #{status}</if>" +
            "<if test='deptId != null'> and dept_id = #{deptId}</if>" +
            "order by id desc limit #{offset}, #{size}" +
            "</script>")
    List<Employee> page(@Param("offset") int offset, @Param("size") int size, @Param("keyword") String keyword, @Param("status") String status, @Param("deptId") Long deptId);

    @Select("<script>" +
            "select count(1) from hr_employee where deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'> and (name like concat('%', #{keyword}, '%') or emp_no like concat('%', #{keyword}, '%'))</if>" +
            "<if test='status != null and status != \"\"'> and employment_status = #{status}</if>" +
            "<if test='deptId != null'> and dept_id = #{deptId}</if>" +
            "</script>")
    long count(@Param("keyword") String keyword, @Param("status") String status, @Param("deptId") Long deptId);

    @Insert("insert into hr_employee(emp_no, name, dept_id, position_id, employment_status, hire_date, created_at, updated_at, deleted) " +
            "values(#{empNo}, #{name}, #{deptId}, #{positionId}, #{employmentStatus}, #{hireDate}, now(), now(), 0)")
    int insert(Employee employee);

    @Update("update hr_employee set name = #{name}, dept_id = #{deptId}, position_id = #{positionId}, employment_status = #{employmentStatus}, hire_date = #{hireDate}, updated_at = now() where id = #{id} and deleted = 0")
    int update(Employee employee);

    @Update("update hr_employee set employment_status = 'LEAVE', leave_date = #{leaveDate}, updated_at = now() where id = #{id} and deleted = 0")
    int leave(@Param("id") Long id, @Param("leaveDate") LocalDate leaveDate);

    @Update("update hr_employee set employment_status = 'ONBOARD', updated_at = now() where id = #{id} and deleted = 0")
    int regularize(@Param("id") Long id);

    @Update("update hr_employee set dept_id = #{deptId}, position_id = #{positionId}, updated_at = now() where id = #{id} and deleted = 0")
    int transfer(@Param("id") Long id, @Param("deptId") Long deptId, @Param("positionId") Long positionId);

    @Select("select id, emp_no, name, dept_id, position_id, employment_status, hire_date, leave_date from hr_employee where id = #{id} and deleted = 0 limit 1")
    Employee findById(Long id);

    @Select("select count(1) from hr_employee where deleted = 0 and employment_status = 'ONBOARD'")
    long countOnboard();

    @Select("select count(1) from hr_employee where deleted = 0 and employment_status = 'LEAVE' and date_format(leave_date, '%Y-%m') = date_format(curdate(), '%Y-%m')")
    long countLeaveThisMonth();

    @Select("select count(1) from hr_employee where deleted = 0 and date_format(hire_date, '%Y-%m') = date_format(curdate(), '%Y-%m')")
    long countHireThisMonth();

    @Insert("insert into hr_employee_change_log(employee_id, change_type, before_json, after_json, change_reason, operator_user_id, change_time) " +
            "values(#{employeeId}, #{changeType}, #{beforeJson}, #{afterJson}, #{changeReason}, #{operatorUserId}, now())")
    int insertChangeLog(@Param("employeeId") Long employeeId,
                        @Param("changeType") String changeType,
                        @Param("beforeJson") String beforeJson,
                        @Param("afterJson") String afterJson,
                        @Param("changeReason") String changeReason,
                        @Param("operatorUserId") Long operatorUserId);

    @Select("select dept_id as deptId, count(1) as employeeCount from hr_employee where deleted = 0 group by dept_id order by employeeCount desc")
    List<Map<String, Object>> deptEmployeeStats();

    @Select("select dept_id as deptId, count(1) as totalEmployeeCount, " +
            "sum(case when employment_status = 'ONBOARD' then 1 else 0 end) as onboardCount, " +
            "round(sum(case when employment_status = 'ONBOARD' then 1 else 0 end) / count(1), 4) as onboardRatio " +
            "from hr_employee where deleted = 0 group by dept_id order by totalEmployeeCount desc")
    List<Map<String, Object>> talentPipelineStats();

    @Select("select e.dept_id as deptId, s.salary_month as salaryMonth, round(avg(s.final_salary), 2) as avgSalary, min(s.final_salary) as minSalary, max(s.final_salary) as maxSalary " +
            "from hr_salary_record s join hr_employee e on s.employee_id = e.id where e.deleted = 0 " +
            "group by e.dept_id, s.salary_month order by s.salary_month desc, e.dept_id")
    List<Map<String, Object>> salaryStructureStats();
}
