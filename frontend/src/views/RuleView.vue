<template>
  <el-card>
    <el-space>
      <el-button type="primary" @click="openCreate">新建规则</el-button>
      <el-button @click="load">刷新</el-button>
    </el-space>
    <el-table :data="list.records" style="margin-top: 12px">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="ruleCode" label="规则编码" />
      <el-table-column prop="ruleName" label="规则名称" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作">
        <template #default="{ row }">
          <el-button link type="success" @click="publish(row)">发布</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-divider>规则版本差异审计</el-divider>
    <el-table :data="audit.records">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="ruleId" label="规则ID" />
      <el-table-column prop="fromVersion" label="旧版本" />
      <el-table-column prop="toVersion" label="新版本" />
      <el-table-column prop="diffJson" label="差异JSON" />
      <el-table-column prop="createdAt" label="时间" />
    </el-table>
  </el-card>

  <el-dialog v-model="dialog.visible" title="新建规则">
    <el-form label-width="100">
      <el-form-item label="规则编码"><el-input v-model="dialog.form.ruleCode" /></el-form-item>
      <el-form-item label="规则名称"><el-input v-model="dialog.form.ruleName" /></el-form-item>
      <el-form-item label="规则类型"><el-input v-model="dialog.form.ruleType" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialog.visible = false">取消</el-button>
      <el-button type="primary" @click="submit">保存</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="publishDialog.visible" title="发布规则">
    <el-form label-width="100">
      <el-form-item label="版本号"><el-input v-model="publishDialog.form.versionNo" /></el-form-item>
      <el-form-item label="配置JSON"><el-input v-model="publishDialog.form.configJson" type="textarea" /></el-form-item>
      <el-form-item label="变更说明"><el-input v-model="publishDialog.form.changeNote" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="publishDialog.visible = false">取消</el-button>
      <el-button type="primary" @click="submitPublish">提交审批</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive } from "vue";
import { ElMessage } from "element-plus";
import { createRule, publishRule, rulePage, ruleVersionAuditPage } from "../api/rule";

const list = reactive({ pageNum: 1, pageSize: 10, total: 0, records: [] });
const dialog = reactive({ visible: false, form: { ruleCode: "", ruleName: "", ruleType: "WARNING" } });
const audit = reactive({ pageNum: 1, pageSize: 10, total: 0, records: [] });
const publishDialog = reactive({ visible: false, ruleId: null, form: { versionNo: "v1.1", configJson: "{\"threshold\":0.15}", changeNote: "" } });

function openCreate() {
  dialog.visible = true;
}

async function submit() {
  await createRule(dialog.form);
  dialog.visible = false;
  ElMessage.success("规则已创建");
  await load();
}

async function publish(row) {
  publishDialog.ruleId = row.id;
  publishDialog.visible = true;
}

async function submitPublish() {
  await publishRule({ ruleId: publishDialog.ruleId, ...publishDialog.form });
  publishDialog.visible = false;
  ElMessage.success("规则发布审批已提交");
  await load();
}

async function load() {
  const [res, auditRes] = await Promise.all([
    rulePage({ pageNum: 1, pageSize: 10 }),
    ruleVersionAuditPage({ pageNum: 1, pageSize: 10 })
  ]);
  if (res.code === 0) Object.assign(list, res.data || {});
  if (auditRes.code === 0) Object.assign(audit, auditRes.data || {});
}

onMounted(load);
</script>
