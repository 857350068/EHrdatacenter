USE hr_datacenter;
SET NAMES utf8mb4;

INSERT INTO hr_dept (id, dept_code, dept_name, parent_id, status, deleted)
VALUES
  (1, 'HQ', '总部', 0, 1, 0),
  (2, 'HR', '人力资源部', 1, 1, 0),
  (3, 'TECH', '技术中心', 1, 1, 0)
ON DUPLICATE KEY UPDATE dept_name = VALUES(dept_name), status = VALUES(status);

INSERT INTO hr_position (id, position_code, position_name, position_level, status)
VALUES
  (1, 'HRM', 'HR经理', 'P6', 1),
  (2, 'HRS', 'HR专员', 'P4', 1),
  (3, 'RD', '研发工程师', 'P5', 1)
ON DUPLICATE KEY UPDATE position_name = VALUES(position_name);

INSERT INTO sys_role (id, role_code, role_name, data_scope, status, deleted)
VALUES
  (1, 'ROLE_ADMIN', '系统管理员', 'ALL', 1, 0),
  (2, 'ROLE_HR_ADMIN', 'HR管理员', 'ALL', 1, 0),
  (3, 'ROLE_MANAGER', '部门负责人', 'DEPT', 1, 0)
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name), data_scope = VALUES(data_scope);

-- 演示环境默认明文密码，后端支持BCrypt和明文兼容；生产环境请替换为BCrypt并关闭明文兼容
INSERT INTO sys_user (id, username, password_hash, real_name, dept_id, status, deleted)
VALUES
  (1, 'admin', '123456', '系统管理员', 1, 1, 0),
  (2, 'hr001', '123456', '张HR', 2, 1, 0),
  (3, 'mgr001', '123456', '李经理', 3, 1, 0)
ON DUPLICATE KEY UPDATE real_name = VALUES(real_name), status = VALUES(status);

INSERT INTO sys_user_role (user_id, role_id)
VALUES (1, 1), (2, 2), (3, 3)
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

INSERT INTO hr_employee (id, emp_no, name, dept_id, position_id, employment_status, hire_date, deleted)
VALUES
  (1001, 'E20260001', '王小明', 3, 3, 'ONBOARD', '2024-03-01', 0),
  (1002, 'E20260002', '赵小兰', 2, 2, 'PROBATION', '2024-05-15', 0),
  (1003, 'E20260003', '李四', 3, 3, 'LEAVE', '2023-11-01', 0)
ON DUPLICATE KEY UPDATE name = VALUES(name), employment_status = VALUES(employment_status);

UPDATE hr_employee SET leave_date = CURDATE() WHERE id = 1003;

INSERT INTO hr_attendance_record (employee_id, work_date, attendance_status, overtime_hours)
VALUES
  (1001, CURDATE(), 'NORMAL', 1.5),
  (1002, CURDATE(), 'LATE', 0.0)
ON DUPLICATE KEY UPDATE attendance_status = VALUES(attendance_status);

INSERT INTO hr_performance_record (employee_id, period_type, period_value, score, level_code)
VALUES
  (1001, 'MONTH', DATE_FORMAT(CURDATE(), '%Y-%m'), 91.50, 'A'),
  (1002, 'MONTH', DATE_FORMAT(CURDATE(), '%Y-%m'), 84.00, 'B')
ON DUPLICATE KEY UPDATE score = VALUES(score);

INSERT INTO hr_salary_record (employee_id, salary_month, final_salary)
VALUES
  (1001, DATE_FORMAT(CURDATE(), '%Y-%m'), 18500.00),
  (1002, DATE_FORMAT(CURDATE(), '%Y-%m'), 12000.00)
ON DUPLICATE KEY UPDATE final_salary = VALUES(final_salary);

INSERT INTO hr_rule (id, rule_code, rule_name, rule_type, current_version, status, created_by, updated_by)
VALUES
  (1, 'RULE_LEAVE_RATE', '离职率预警规则', 'WARNING', 'v1.0', 'ACTIVE', 1, 1)
ON DUPLICATE KEY UPDATE current_version = VALUES(current_version), status = VALUES(status);

INSERT INTO hr_rule_version (rule_id, version_no, config_json, is_active, published_by, published_at, created_by, updated_by)
VALUES
  (1, 'v1.0', '{"threshold":0.12}', 1, 1, NOW(), 1, 1)
ON DUPLICATE KEY UPDATE is_active = VALUES(is_active);

INSERT INTO hr_rule_version_audit (rule_id, from_version, to_version, diff_json, published_by)
VALUES
  (1, NULL, 'v1.0', '{"created":"init"}', 1);

INSERT INTO hr_warning_record (warning_no, warning_type, employee_id, dept_id, risk_level, score, reason_json, status)
VALUES
  ('W2026040001', 'TURNOVER', 1002, 2, 'MIDDLE', 66.50, '{"reason":"请假偏高"}', 'OPEN'),
  ('W2026040002', 'TURNOVER', 1001, 3, 'HIGH', 86.00, '{"reason":"绩效波动"}', 'PROCESSING')
ON DUPLICATE KEY UPDATE status = VALUES(status), score = VALUES(score);

INSERT INTO hr_report_template (id, template_code, template_name, report_type, config_json, status, created_by, updated_by, deleted)
VALUES
  (1, 'RPT_ORG_WEEK', '组织效能周报', 'ORG', '{}', 1, 1, 1, 0)
ON DUPLICATE KEY UPDATE template_name = VALUES(template_name);

INSERT INTO hr_report_instance (template_id, report_name, period_start, period_end, file_url, status, trigger_type, generated_by, generated_at, deleted)
VALUES
  (1, '组织效能周报', DATE_SUB(CURDATE(), INTERVAL 7 DAY), CURDATE(), '/download/report/demo.xlsx', 'SUCCESS', 'SCHEDULE', 1, NOW(), 0),
  (1, '组织效能周报-失败示例', DATE_SUB(CURDATE(), INTERVAL 14 DAY), DATE_SUB(CURDATE(), INTERVAL 8 DAY), '', 'FAILED', 'MANUAL', 1, NOW(), 0);

INSERT INTO hr_sync_task (task_code, task_name, task_type, source_table, target_table, sync_mode, status, last_success_time, next_run_time, deleted)
VALUES
  ('SYNC_EMP_INCR', '员工增量同步', 'FCT', 'hr_employee', 'ods_hr_employee', 'INCR', 'SUCCESS', NOW(), DATE_ADD(NOW(), INTERVAL 1 HOUR), 0)
ON DUPLICATE KEY UPDATE status = VALUES(status), last_success_time = VALUES(last_success_time);

INSERT INTO hr_approval_request (business_type, business_id, business_key, title, content_json, status, applicant_user_id, current_approver_user_id, deleted)
VALUES
  ('REGULARIZATION', 1002, 'EMP-1002', '赵小兰转正申请', '{"employeeId":1002,"targetStatus":"ONBOARD"}', 'PENDING', 2, 3, 0),
  ('TRANSFER', 1001, 'EMP-1001', '王小明调岗申请', '{"employeeId":1001,"newDeptId":2,"newPositionId":2}', 'PENDING', 2, 3, 0);

INSERT INTO hr_data_quality_task (task_code, stat_date, complete_rate, unique_rate, consistency_rate, timeliness_rate, issue_count, status, report_json)
VALUES
  ('QUALITY-DEMO-001', CURDATE(), 0.9850, 0.9930, 0.9780, 0.9890, 3, 'SUCCESS', '{"issue":"字段缺失3条"}');
