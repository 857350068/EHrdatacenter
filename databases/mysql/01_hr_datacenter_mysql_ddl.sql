-- HR Data Center MySQL DDL (标准模式)
CREATE DATABASE IF NOT EXISTS hr_datacenter DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE hr_datacenter;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS sys_role_menu;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_menu;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS hr_employee_change_log;
DROP TABLE IF EXISTS hr_data_quality_task;
DROP TABLE IF EXISTS hr_approval_record;
DROP TABLE IF EXISTS hr_approval_request;
DROP TABLE IF EXISTS hr_salary_record;
DROP TABLE IF EXISTS hr_performance_record;
DROP TABLE IF EXISTS hr_attendance_record;
DROP TABLE IF EXISTS hr_employee;
DROP TABLE IF EXISTS hr_position;
DROP TABLE IF EXISTS hr_dept;
DROP TABLE IF EXISTS hr_rule_version;
DROP TABLE IF EXISTS hr_rule_version_audit;
DROP TABLE IF EXISTS hr_rule;
DROP TABLE IF EXISTS hr_warning_record;
DROP TABLE IF EXISTS hr_warning_model;
DROP TABLE IF EXISTS hr_report_instance;
DROP TABLE IF EXISTS hr_report_template;
DROP TABLE IF EXISTS hr_sync_task;
DROP TABLE IF EXISTS sys_operation_log;

CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  real_name VARCHAR(64) NOT NULL,
  mobile VARCHAR(20) DEFAULT NULL,
  email VARCHAR(128) DEFAULT NULL,
  dept_id BIGINT DEFAULT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  deleted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_sys_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  role_code VARCHAR(64) NOT NULL,
  role_name VARCHAR(64) NOT NULL,
  data_scope VARCHAR(16) NOT NULL DEFAULT 'SELF',
  status TINYINT NOT NULL DEFAULT 1,
  deleted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_sys_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_menu (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  parent_id BIGINT NOT NULL DEFAULT 0,
  menu_name VARCHAR(128) NOT NULL,
  menu_path VARCHAR(255) DEFAULT NULL,
  perm_code VARCHAR(128) DEFAULT NULL,
  menu_type VARCHAR(16) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_user_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_sys_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_role_menu (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  role_id BIGINT NOT NULL,
  menu_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_sys_role_menu (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_dept (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  dept_code VARCHAR(64) NOT NULL,
  dept_name VARCHAR(128) NOT NULL,
  parent_id BIGINT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  deleted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_hr_dept_code (dept_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_position (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  position_code VARCHAR(64) NOT NULL,
  position_name VARCHAR(128) NOT NULL,
  position_level VARCHAR(32) DEFAULT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_hr_position_code (position_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_employee (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  emp_no VARCHAR(64) NOT NULL,
  name VARCHAR(64) NOT NULL,
  dept_id BIGINT NOT NULL,
  position_id BIGINT NOT NULL,
  employment_status VARCHAR(16) NOT NULL DEFAULT 'ONBOARD',
  hire_date DATE NOT NULL,
  leave_date DATE DEFAULT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_hr_employee_emp_no (emp_no),
  KEY idx_hr_employee_dept_status_created (dept_id, employment_status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_employee_change_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  employee_id BIGINT NOT NULL,
  change_type VARCHAR(32) NOT NULL,
  before_json TEXT,
  after_json TEXT,
  change_reason VARCHAR(255) DEFAULT NULL,
  operator_user_id BIGINT DEFAULT NULL,
  change_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_approval_request (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  business_type VARCHAR(32) NOT NULL,
  business_id BIGINT DEFAULT NULL,
  business_key VARCHAR(64) DEFAULT NULL,
  title VARCHAR(255) NOT NULL,
  content_json TEXT,
  status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
  applicant_user_id BIGINT DEFAULT NULL,
  current_approver_user_id BIGINT DEFAULT NULL,
  decided_by BIGINT DEFAULT NULL,
  decided_at DATETIME DEFAULT NULL,
  decision_note VARCHAR(255) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_hr_approval_business (business_type, business_id),
  KEY idx_hr_approval_status_created (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_approval_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  request_id BIGINT NOT NULL,
  action VARCHAR(16) NOT NULL,
  actor_user_id BIGINT DEFAULT NULL,
  actor_name VARCHAR(64) DEFAULT NULL,
  action_note VARCHAR(255) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_hr_approval_record_req (request_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_attendance_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  employee_id BIGINT NOT NULL,
  work_date DATE NOT NULL,
  attendance_status VARCHAR(16) NOT NULL,
  overtime_hours DECIMAL(6,2) NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_hr_attendance_emp_date (employee_id, work_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_performance_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  employee_id BIGINT NOT NULL,
  period_type VARCHAR(16) NOT NULL,
  period_value VARCHAR(32) NOT NULL,
  score DECIMAL(5,2) NOT NULL,
  level_code VARCHAR(16) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_hr_perf_emp_period (employee_id, period_type, period_value)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_salary_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  employee_id BIGINT NOT NULL,
  salary_month VARCHAR(7) NOT NULL,
  final_salary DECIMAL(12,2) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_hr_salary_emp_month (employee_id, salary_month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_rule (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  rule_code VARCHAR(64) NOT NULL,
  rule_name VARCHAR(128) NOT NULL,
  rule_type VARCHAR(32) NOT NULL,
  current_version VARCHAR(32) DEFAULT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'DRAFT',
  created_by BIGINT DEFAULT NULL,
  updated_by BIGINT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_hr_rule_code (rule_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_rule_version (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  rule_id BIGINT NOT NULL,
  version_no VARCHAR(32) NOT NULL,
  config_json TEXT NOT NULL,
  is_active TINYINT NOT NULL DEFAULT 0,
  published_by BIGINT DEFAULT NULL,
  published_at DATETIME DEFAULT NULL,
  change_note VARCHAR(255) DEFAULT NULL,
  created_by BIGINT DEFAULT NULL,
  updated_by BIGINT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_hr_rule_version (rule_id, version_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_rule_version_audit (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  rule_id BIGINT NOT NULL,
  from_version VARCHAR(32) DEFAULT NULL,
  to_version VARCHAR(32) NOT NULL,
  diff_json TEXT,
  published_by BIGINT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_hr_rule_audit_rule_time (rule_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_warning_model (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  model_code VARCHAR(64) NOT NULL,
  model_name VARCHAR(128) NOT NULL,
  version_no VARCHAR(32) NOT NULL,
  feature_weight_json TEXT,
  status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
  created_by BIGINT DEFAULT NULL,
  updated_by BIGINT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_hr_warning_model (model_code, version_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_warning_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  warning_no VARCHAR(64) NOT NULL,
  warning_type VARCHAR(32) NOT NULL,
  employee_id BIGINT DEFAULT NULL,
  dept_id BIGINT DEFAULT NULL,
  risk_level VARCHAR(16) NOT NULL,
  score DECIMAL(10,2) NOT NULL DEFAULT 0,
  reason_json TEXT,
  status VARCHAR(16) NOT NULL DEFAULT 'OPEN',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  closed_at DATETIME DEFAULT NULL,
  UNIQUE KEY uk_hr_warning_no (warning_no),
  KEY idx_hr_warning_record_risk_status_created (risk_level, status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_report_template (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  template_code VARCHAR(64) NOT NULL,
  template_name VARCHAR(128) NOT NULL,
  report_type VARCHAR(32) NOT NULL,
  config_json TEXT,
  status TINYINT NOT NULL DEFAULT 1,
  created_by BIGINT DEFAULT NULL,
  updated_by BIGINT DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_hr_report_template_code (template_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_report_instance (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  template_id BIGINT NOT NULL,
  report_name VARCHAR(128) NOT NULL,
  period_start DATE NOT NULL,
  period_end DATE NOT NULL,
  file_url VARCHAR(255) DEFAULT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'INIT',
  trigger_type VARCHAR(16) NOT NULL DEFAULT 'MANUAL',
  generated_by BIGINT DEFAULT NULL,
  generated_at DATETIME DEFAULT NULL,
  retry_count INT NOT NULL DEFAULT 0,
  error_message VARCHAR(255) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  KEY idx_hr_report_instance_template_generated (template_id, generated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_sync_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  task_code VARCHAR(64) NOT NULL,
  task_name VARCHAR(128) NOT NULL,
  task_type VARCHAR(32) NOT NULL,
  source_table VARCHAR(128) NOT NULL,
  target_table VARCHAR(128) NOT NULL,
  sync_mode VARCHAR(16) NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'INIT',
  last_success_time DATETIME DEFAULT NULL,
  next_run_time DATETIME DEFAULT NULL,
  error_message VARCHAR(255) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_hr_sync_task_code (task_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE hr_data_quality_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  task_code VARCHAR(64) NOT NULL,
  stat_date DATE NOT NULL,
  complete_rate DECIMAL(10,4) NOT NULL DEFAULT 0,
  unique_rate DECIMAL(10,4) NOT NULL DEFAULT 0,
  consistency_rate DECIMAL(10,4) NOT NULL DEFAULT 0,
  timeliness_rate DECIMAL(10,4) NOT NULL DEFAULT 0,
  issue_count INT NOT NULL DEFAULT 0,
  status VARCHAR(16) NOT NULL DEFAULT 'SUCCESS',
  report_json TEXT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_hr_quality_task_code (task_code),
  KEY idx_hr_quality_stat_date (stat_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_operation_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  module_name VARCHAR(64) NOT NULL,
  operation_type VARCHAR(32) NOT NULL,
  operation_desc VARCHAR(500),
  request_uri VARCHAR(255),
  request_method VARCHAR(16),
  operator_user_id BIGINT,
  operator_name VARCHAR(64),
  success_flag TINYINT NOT NULL DEFAULT 1,
  cost_ms BIGINT DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET FOREIGN_KEY_CHECKS = 1;
