<template>
  <el-card>
    <el-space style="margin-bottom: 12px">
      <el-button type="success" @click="openTemplateDialog">新增模板</el-button>
    </el-space>
    <el-table :data="templates.records" style="margin-bottom: 16px">
      <el-table-column prop="id" label="模板ID" width="90" />
      <el-table-column prop="templateCode" label="模板编码" />
      <el-table-column prop="templateName" label="模板名称" />
      <el-table-column prop="reportType" label="类型" />
    </el-table>

    <el-space>
      <el-button type="primary" @click="generate">生成报表</el-button>
      <el-button @click="load">刷新</el-button>
    </el-space>
    <el-table :data="list.records" style="margin-top: 12px">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="reportName" label="报表名称" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="retryCount" label="重试次数" />
      <el-table-column prop="errorMessage" label="失败原因" />
      <el-table-column prop="generatedAt" label="生成时间" />
      <el-table-column label="操作">
        <template #default="{ row }">
          <el-button link type="success" @click="exportOne(row.id)">导出</el-button>
          <el-button v-if="row.status === 'FAILED'" link type="warning" @click="retry(row.id)">失败重试</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="templateDialog.visible" title="新增报表模板" width="520px">
    <el-form label-width="100">
      <el-form-item label="模板编码"><el-input v-model="templateDialog.form.templateCode" /></el-form-item>
      <el-form-item label="模板名称"><el-input v-model="templateDialog.form.templateName" /></el-form-item>
      <el-form-item label="报表类型"><el-input v-model="templateDialog.form.reportType" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="templateDialog.visible = false">取消</el-button>
      <el-button type="primary" @click="createTemplate">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive } from "vue";
import { ElMessage } from "element-plus";
import { createReportTemplate, exportReport, generateReport, reportPage, reportTemplatePage, retryReport } from "../api/report";

const list = reactive({ pageNum: 1, pageSize: 10, total: 0, records: [] });
const templates = reactive({ pageNum: 1, pageSize: 10, total: 0, records: [] });
const templateDialog = reactive({
  visible: false,
  form: { templateCode: "", templateName: "", reportType: "ORG" }
});

function openTemplateDialog() {
  templateDialog.visible = true;
}

async function generate() {
  await generateReport({ templateId: 1, periodStart: "2026-04-01", periodEnd: "2026-04-30" });
  ElMessage.success("报表已生成");
  await load();
}

async function exportOne(id) {
  const res = await exportReport(id);
  ElMessage.success(`导出地址: ${res?.data?.downloadUrl || ""}`);
}

async function retry(id) {
  await retryReport(id, { reason: "手工重试" });
  ElMessage.success("重试成功");
  await load();
}

async function load() {
  const [instanceRes, templateRes] = await Promise.all([
    reportPage({ pageNum: 1, pageSize: 10 }),
    reportTemplatePage({ pageNum: 1, pageSize: 10 })
  ]);
  if (instanceRes.code === 0) Object.assign(list, instanceRes.data || {});
  if (templateRes.code === 0) Object.assign(templates, templateRes.data || {});
}

async function createTemplate() {
  await createReportTemplate(templateDialog.form);
  templateDialog.visible = false;
  ElMessage.success("模板已创建");
  await load();
}

onMounted(load);
</script>
