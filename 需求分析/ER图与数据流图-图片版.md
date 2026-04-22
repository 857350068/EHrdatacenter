# ER图与数据流图（图片版源文件）

> 说明：本文件使用 Mermaid 绘图语法，可在 Markdown 预览中直接显示。  
> 如需“图片版”用于论文或PPT，请在支持Mermaid导出的工具中导出 PNG/SVG。

## 1. 核心ER图（业务库）

```mermaid
erDiagram
  SYS_USER ||--o{ SYS_USER_ROLE : has
  SYS_ROLE ||--o{ SYS_USER_ROLE : assigned
  SYS_ROLE ||--o{ SYS_ROLE_MENU : grants
  SYS_MENU ||--o{ SYS_ROLE_MENU : contains

  HR_DEPT ||--o{ HR_EMPLOYEE : contains
  HR_POSITION ||--o{ HR_EMPLOYEE : maps
  HR_EMPLOYEE ||--o{ HR_EMPLOYEE_CHANGE_LOG : changed

  HR_EMPLOYEE ||--o{ HR_ATTENDANCE_RECORD : attendance
  HR_EMPLOYEE ||--o{ HR_LEAVE_RECORD : leave
  HR_EMPLOYEE ||--o{ HR_PERFORMANCE_RECORD : performance
  HR_EMPLOYEE ||--o{ HR_SALARY_RECORD : salary
  HR_EMPLOYEE ||--o{ HR_TRAINING_RECORD : training

  HR_RULE ||--o{ HR_RULE_VERSION : versioned
  HR_WARNING_MODEL ||--o{ HR_WARNING_RECORD : generates
  HR_REPORT_TEMPLATE ||--o{ HR_REPORT_INSTANCE : generates

  SYS_USER {
    bigint id PK
    varchar username UK
    varchar password_hash
    bigint dept_id
    tinyint status
  }
  HR_DEPT {
    bigint id PK
    varchar dept_code UK
    varchar dept_name
    bigint parent_id
  }
  HR_EMPLOYEE {
    bigint id PK
    varchar emp_no UK
    varchar name
    bigint dept_id FK
    bigint position_id FK
    varchar employment_status
  }
  HR_WARNING_RECORD {
    bigint id PK
    varchar warning_no UK
    varchar warning_type
    varchar risk_level
    varchar status
  }
```

## 2. 数据流图（采集 -> 治理 -> 分析 -> 应用）

```mermaid
flowchart LR
  A1[员工/考勤/绩效/薪酬/培训/招聘] --> A2[MySQL业务库]
  A2 --> B1[同步任务调度]
  B1 --> B2[Hive ODS层]
  B2 --> C1[DWD清洗层]
  C1 --> C2[DWS主题层]
  C2 --> C3[ADS应用层]
  C3 --> D1[首页看板]
  C3 --> D2[组织效能]
  C3 --> D3[人才梯队]
  C3 --> D4[薪酬分析]
  C3 --> D5[预警分析]
  D5 --> E1[预警处置闭环]
  E1 --> A2
```

## 3. 权限与访问控制流图

```mermaid
flowchart TD
  U[用户登录] --> T[签发Token]
  T --> G[网关/后端拦截器]
  G --> R[角色鉴权 RBAC]
  R --> D[数据权限过滤 ALL/DEPT/SELF]
  D --> API[业务接口返回]
  API --> LOG[审计日志记录]
```

## 4. 导出建议

- 论文插图建议：
  - 图1：核心ER图
  - 图2：数据流图
  - 图3：权限控制流图
- 导出格式优先 `SVG`，在Word中不易失真。
- 如答辩PPT使用，建议导出 `PNG`（1920宽度以上）。

