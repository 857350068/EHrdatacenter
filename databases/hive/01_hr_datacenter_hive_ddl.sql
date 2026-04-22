CREATE DATABASE IF NOT EXISTS hr_datacenter_dw COMMENT 'HR数据中心数仓';
USE hr_datacenter_dw;

SET hive.exec.dynamic.partition=true;
SET hive.exec.dynamic.partition.mode=nonstrict;

-- ODS
CREATE TABLE IF NOT EXISTS ods_hr_employee (
  id BIGINT,
  emp_no STRING,
  name STRING,
  dept_id BIGINT,
  position_id BIGINT,
  employment_status STRING,
  hire_date DATE,
  leave_date DATE,
  updated_at TIMESTAMP
) PARTITIONED BY (dt STRING) STORED AS ORC;

CREATE TABLE IF NOT EXISTS ods_hr_warning_record (
  id BIGINT,
  warning_no STRING,
  warning_type STRING,
  employee_id BIGINT,
  dept_id BIGINT,
  risk_level STRING,
  score DECIMAL(10,2),
  status STRING,
  created_at TIMESTAMP
) PARTITIONED BY (dt STRING) STORED AS ORC;

CREATE TABLE IF NOT EXISTS ods_hr_salary_record (
  id BIGINT,
  employee_id BIGINT,
  salary_month STRING,
  final_salary DECIMAL(12,2),
  created_at TIMESTAMP
) PARTITIONED BY (dt STRING) STORED AS ORC;

-- DWD
CREATE TABLE IF NOT EXISTS dwd_hr_employee (
  id BIGINT,
  emp_no STRING,
  emp_name STRING,
  dept_id BIGINT,
  position_id BIGINT,
  employment_status STRING,
  hire_date DATE,
  tenure_days INT
) PARTITIONED BY (dt STRING) STORED AS ORC;

CREATE TABLE IF NOT EXISTS dwd_hr_warning (
  warning_id BIGINT,
  warning_type STRING,
  employee_id BIGINT,
  dept_id BIGINT,
  risk_level STRING,
  score DECIMAL(10,2),
  status STRING
) PARTITIONED BY (dt STRING) STORED AS ORC;

-- DWS
CREATE TABLE IF NOT EXISTS dws_org_efficiency_day (
  stat_date DATE,
  dept_id BIGINT,
  employee_count BIGINT,
  avg_salary DECIMAL(12,2),
  avg_score DECIMAL(6,2)
) PARTITIONED BY (dt STRING) STORED AS ORC;

CREATE TABLE IF NOT EXISTS dws_warning_summary_day (
  stat_date DATE,
  risk_level STRING,
  warning_count BIGINT,
  open_count BIGINT,
  closed_count BIGINT
) PARTITIONED BY (dt STRING) STORED AS ORC;

-- ADS
CREATE TABLE IF NOT EXISTS ads_dashboard_overview (
  stat_date DATE,
  total_employees BIGINT,
  onboard_count_month BIGINT,
  leave_count_month BIGINT,
  turnover_rate_month DECIMAL(10,4),
  high_risk_count BIGINT
) PARTITIONED BY (dt STRING) STORED AS ORC;

CREATE TABLE IF NOT EXISTS ads_org_efficiency_rank (
  stat_date DATE,
  dept_id BIGINT,
  employee_count BIGINT,
  efficiency_score DECIMAL(8,2),
  rank_no INT
) PARTITIONED BY (dt STRING) STORED AS ORC;
