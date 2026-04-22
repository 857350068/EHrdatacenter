# Swagger/OpenAPI 使用说明

## 1. 文档文件

- OpenAPI 导出版：`需求分析/openapi-hr-datacenter-v1.yaml`

## 2. 查看方式（推荐）

### 方式A：Swagger Editor（在线）

1. 打开 [Swagger Editor](https://editor.swagger.io/)
2. 复制 `openapi-hr-datacenter-v1.yaml` 全文粘贴
3. 右侧即可浏览接口并导出 JSON/YAML

### 方式B：Apifox/ApiPost 导入

1. 新建项目
2. 选择“导入 OpenAPI 3.0”
3. 导入 `openapi-hr-datacenter-v1.yaml`
4. 配置环境地址：`http://192.168.116.131:8080/api`

### 方式C：本地 Swagger UI

可将 `openapi-hr-datacenter-v1.yaml` 放入 Swagger UI 静态目录进行本地展示。

## 3. 鉴权说明

- 接口采用 `Bearer Token`
- 登录接口获取Token后，在Swagger授权框中填写：

```text
Bearer <your_token>
```

## 4. 答辩建议展示点

- 展示接口分组（认证、员工、分析、预警、规则模型、报表）
- 演示运行模式接口：`GET /system/runtime/profile`
- 演示员工分页接口和预警列表接口
- 展示统一响应结构与错误码规范

