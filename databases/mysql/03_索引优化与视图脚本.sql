USE hr_datacenter;
SET NAMES utf8mb4;

-- =====================================================
-- 1. 索引优化（可重复执行）
-- =====================================================

DROP PROCEDURE IF EXISTS sp_add_index_if_not_exists;
DELIMITER $$
CREATE PROCEDURE sp_add_index_if_not_exists (
  IN p_table_name VARCHAR(128),
  IN p_index_name VARCHAR(128),
  IN p_index_columns VARCHAR(500)
)
BEGIN
  DECLARE v_cnt INT DEFAULT 0;
  DECLARE v_sql TEXT;

  SELECT COUNT(1)
    INTO v_cnt
    FROM information_schema.statistics
   WHERE table_schema = DATABASE()
     AND table_name = p_table_name
     AND index_name = p_index_name;

  IF v_cnt = 0 THEN
    SET v_sql = CONCAT(
      'ALTER TABLE `', p_table_name, '` ',
      'ADD INDEX `', p_index_name, '` (', p_index_columns, ')'
    );
    PREPARE stmt FROM v_sql;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$
DELIMITER ;

-- 1.1 首页总览/员工模块
CALL sp_add_index_if_not_exists('hr_employee', 'idx_emp_status_hire_dept', 'employment_status, hire_date, dept_id');
CALL sp_add_index_if_not_exists('hr_employee', 'idx_emp_dept_pos_status', 'dept_id, position_id, employment_status');
CALL sp_add_index_if_not_exists('hr_employee', 'idx_emp_leave_date', 'leave_date');
CALL sp_add_index_if_not_exists('hr_employee', 'idx_emp_updated_at', 'updated_at');

-- 1.2 考勤分析
CALL sp_add_index_if_not_exists('hr_attendance_record', 'idx_att_workdate_status', 'work_date, attendance_status');
CALL sp_add_index_if_not_exists('hr_attendance_record', 'idx_att_emp_workdate', 'employee_id, work_date');

-- 1.3 请假分析
CALL sp_add_index_if_not_exists('hr_leave_record', 'idx_leave_time_status', 'start_time, end_time, approve_status');
CALL sp_add_index_if_not_exists('hr_leave_record', 'idx_leave_emp_time', 'employee_id, start_time');

-- 1.4 绩效分析
CALL sp_add_index_if_not_exists('hr_performance_record', 'idx_perf_period_score', 'period_value, score');
CALL sp_add_index_if_not_exists('hr_performance_record', 'idx_perf_emp_period', 'employee_id, period_type, period_value');

-- 1.5 薪酬分析
CALL sp_add_index_if_not_exists('hr_salary_record', 'idx_salary_month_emp', 'salary_month, employee_id');
CALL sp_add_index_if_not_exists('hr_salary_record', 'idx_salary_month_final', 'salary_month, final_salary');

-- 1.6 预警分析
CALL sp_add_index_if_not_exists('hr_warning_record', 'idx_warn_type_level_time', 'warning_type, risk_level, created_at');
CALL sp_add_index_if_not_exists('hr_warning_record', 'idx_warn_status_time', 'status, created_at');
CALL sp_add_index_if_not_exists('hr_warning_record', 'idx_warn_dept_time', 'dept_id, created_at');

-- 1.7 报表中心
CALL sp_add_index_if_not_exists('hr_report_instance', 'idx_report_status_time', 'status, created_at');
CALL sp_add_index_if_not_exists('hr_report_instance', 'idx_report_period', 'period_start, period_end');
CALL sp_add_index_if_not_exists('hr_report_instance', 'idx_report_retry_status', 'status, retry_count, updated_at');

-- 1.8 日志审计
CALL sp_add_index_if_not_exists('sys_operation_log', 'idx_log_time_module', 'created_at, module_name');
CALL sp_add_index_if_not_exists('sys_operation_log', 'idx_log_operator_time', 'operator_user_id, created_at');

-- 1.9 审批/规则审计/数据质量
CALL sp_add_index_if_not_exists('hr_approval_request', 'idx_approval_type_status_time', 'business_type, status, created_at');
CALL sp_add_index_if_not_exists('hr_approval_request', 'idx_approval_approver_status', 'current_approver_user_id, status');
CALL sp_add_index_if_not_exists('hr_rule_version_audit', 'idx_rule_audit_version', 'rule_id, from_version, to_version');
CALL sp_add_index_if_not_exists('hr_data_quality_task', 'idx_quality_status_date', 'status, stat_date');

DROP PROCEDURE IF EXISTS sp_add_index_if_not_exists;

-- =====================================================
-- 2. 视图优化（面向看板/专题分析）
-- =====================================================

-- 2.1 首页总览视图（今日视角）
DROP VIEW IF EXISTS v_dashboard_overview_today;
CREATE VIEW v_dashboard_overview_today AS
SELECT
  CURDATE() AS stat_date,
  SUM(CASE WHEN e.employment_status <> 'LEAVE' THEN 1 ELSE 0 END) AS total_onboard,
  SUM(CASE WHEN DATE_FORMAT(e.hire_date, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m') THEN 1 ELSE 0 END) AS onboard_this_month,
  SUM(CASE WHEN e.leave_date IS NOT NULL AND DATE_FORMAT(e.leave_date, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m') THEN 1 ELSE 0 END) AS leave_this_month,
  ROUND(
    SUM(CASE WHEN e.leave_date IS NOT NULL AND DATE_FORMAT(e.leave_date, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m') THEN 1 ELSE 0 END)
    / NULLIF(SUM(CASE WHEN e.employment_status <> 'LEAVE' THEN 1 ELSE 0 END), 0),
    4
  ) AS turnover_rate_this_month,
  (
    SELECT COUNT(1)
      FROM hr_warning_record w
     WHERE w.risk_level = 'HIGH'
       AND w.status IN ('OPEN', 'PROCESSING')
       AND DATE(w.created_at) <= CURDATE()
  ) AS high_risk_open_count
FROM hr_employee e
WHERE e.deleted = 0;

-- 2.2 部门组织效能视图（月度）
DROP VIEW IF EXISTS v_org_efficiency_monthly;
CREATE VIEW v_org_efficiency_monthly AS
SELECT
  d.id AS dept_id,
  d.dept_name,
  DATE_FORMAT(CURDATE(), '%Y-%m') AS stat_month,
  COUNT(DISTINCT e.id) AS employee_count,
  ROUND(AVG(COALESCE(s.final_salary, 0)), 2) AS avg_salary,
  ROUND(AVG(COALESCE(p.score, 0)), 2) AS avg_performance_score,
  ROUND(AVG(CASE WHEN a.attendance_status = 'ABSENT' THEN 1 ELSE 0 END), 4) AS absent_rate,
  ROUND(AVG(COALESCE(a.overtime_hours, 0)), 2) AS overtime_avg_hours,
  ROUND(
    (AVG(COALESCE(p.score, 0)) * 0.6 + (100 - AVG(COALESCE(s.final_salary, 0)) / 300) * 0.4),
    2
  ) AS efficiency_score
FROM hr_dept d
LEFT JOIN hr_employee e
       ON e.dept_id = d.id
      AND e.deleted = 0
      AND e.employment_status <> 'LEAVE'
LEFT JOIN hr_salary_record s
       ON s.employee_id = e.id
      AND s.salary_month = DATE_FORMAT(CURDATE(), '%Y-%m')
LEFT JOIN hr_performance_record p
       ON p.employee_id = e.id
      AND p.period_type = 'MONTH'
      AND p.period_value = DATE_FORMAT(CURDATE(), '%Y-%m')
LEFT JOIN hr_attendance_record a
       ON a.employee_id = e.id
      AND DATE_FORMAT(a.work_date, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m')
WHERE d.deleted = 0
GROUP BY d.id, d.dept_name;

-- 2.3 预警统计视图（日）
DROP VIEW IF EXISTS v_warning_daily_summary;
CREATE VIEW v_warning_daily_summary AS
SELECT
  DATE(w.created_at) AS stat_date,
  w.warning_type,
  w.risk_level,
  COUNT(1) AS warning_count,
  SUM(CASE WHEN w.status = 'OPEN' THEN 1 ELSE 0 END) AS open_count,
  SUM(CASE WHEN w.status = 'PROCESSING' THEN 1 ELSE 0 END) AS processing_count,
  SUM(CASE WHEN w.status = 'CLOSED' THEN 1 ELSE 0 END) AS closed_count
FROM hr_warning_record w
GROUP BY DATE(w.created_at), w.warning_type, w.risk_level;

-- 2.4 部门薪酬结构视图（月）
DROP VIEW IF EXISTS v_salary_structure_by_dept_month;
CREATE VIEW v_salary_structure_by_dept_month AS
SELECT
  d.id AS dept_id,
  d.dept_name,
  s.salary_month,
  COUNT(1) AS employee_count,
  ROUND(MIN(s.final_salary), 2) AS min_salary,
  ROUND(MAX(s.final_salary), 2) AS max_salary,
  ROUND(AVG(s.final_salary), 2) AS avg_salary,
  ROUND(SUM(s.final_salary), 2) AS total_salary
FROM hr_salary_record s
JOIN hr_employee e
  ON e.id = s.employee_id
 AND e.deleted = 0
JOIN hr_dept d
  ON d.id = e.dept_id
 AND d.deleted = 0
GROUP BY d.id, d.dept_name, s.salary_month;

-- 2.5 人才梯队核心指标视图（部门）
DROP VIEW IF EXISTS v_talent_pipeline_dept;
CREATE VIEW v_talent_pipeline_dept AS
SELECT
  d.id AS dept_id,
  d.dept_name,
  COUNT(e.id) AS total_employee_count,
  SUM(CASE WHEN e.education IN ('硕士', '博士') THEN 1 ELSE 0 END) AS high_education_count,
  ROUND(
    SUM(CASE WHEN e.education IN ('硕士', '博士') THEN 1 ELSE 0 END) / NULLIF(COUNT(e.id), 0),
    4
  ) AS high_education_ratio,
  SUM(CASE WHEN p.level_code = 'A' THEN 1 ELSE 0 END) AS high_perf_count,
  ROUND(
    SUM(CASE WHEN p.level_code = 'A' THEN 1 ELSE 0 END) / NULLIF(COUNT(e.id), 0),
    4
  ) AS high_perf_ratio
FROM hr_dept d
LEFT JOIN hr_employee e
       ON e.dept_id = d.id
      AND e.deleted = 0
      AND e.employment_status <> 'LEAVE'
LEFT JOIN hr_performance_record p
       ON p.employee_id = e.id
      AND p.period_type = 'MONTH'
      AND p.period_value = DATE_FORMAT(CURDATE(), '%Y-%m')
WHERE d.deleted = 0
GROUP BY d.id, d.dept_name;

-- 2.6 审批效率统计视图（日）
DROP VIEW IF EXISTS v_approval_daily_summary;
CREATE VIEW v_approval_daily_summary AS
SELECT
  DATE(created_at) AS stat_date,
  business_type,
  COUNT(1) AS submit_count,
  SUM(CASE WHEN status = 'APPROVED' THEN 1 ELSE 0 END) AS approved_count,
  SUM(CASE WHEN status = 'REJECTED' THEN 1 ELSE 0 END) AS rejected_count,
  SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) AS pending_count
FROM hr_approval_request
WHERE deleted = 0
GROUP BY DATE(created_at), business_type;

-- 2.7 数据质量趋势视图（日）
DROP VIEW IF EXISTS v_data_quality_daily;
CREATE VIEW v_data_quality_daily AS
SELECT
  stat_date,
  ROUND(AVG(complete_rate), 4) AS avg_complete_rate,
  ROUND(AVG(unique_rate), 4) AS avg_unique_rate,
  ROUND(AVG(consistency_rate), 4) AS avg_consistency_rate,
  ROUND(AVG(timeliness_rate), 4) AS avg_timeliness_rate,
  SUM(issue_count) AS issue_count
FROM hr_data_quality_task
GROUP BY stat_date;

-- =====================================================
-- 3. 常用看板查询示例（答辩演示可直接执行）
-- =====================================================

-- 首页概览
-- SELECT * FROM v_dashboard_overview_today;

-- 组织效能月度排行榜
-- SELECT * FROM v_org_efficiency_monthly ORDER BY efficiency_score DESC LIMIT 20;

-- 预警趋势（日）
-- SELECT * FROM v_warning_daily_summary WHERE stat_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY);

-- 部门薪酬结构（月）
-- SELECT * FROM v_salary_structure_by_dept_month WHERE salary_month = DATE_FORMAT(CURDATE(), '%Y-%m');

-- 人才梯队部门画像
-- SELECT * FROM v_talent_pipeline_dept ORDER BY high_perf_ratio DESC;

-- 审批效率趋势
-- SELECT * FROM v_approval_daily_summary WHERE stat_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY);

-- 数据质量趋势
-- SELECT * FROM v_data_quality_daily WHERE stat_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY);

