<template>
  <el-card>
    <el-space>
      <el-select v-model="query.riskLevel" clearable placeholder="风险等级" style="width: 160px">
        <el-option label="高" value="HIGH" />
        <el-option label="中" value="MIDDLE" />
        <el-option label="低" value="LOW" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
    </el-space>
    <el-table :data="list.records" style="margin-top: 12px">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="warningType" label="类型" />
      <el-table-column prop="riskLevel" label="风险等级" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作">
        <template #default="{ row }">
          <el-button link type="success" @click="handle(row.id, 'CLOSED')">关闭</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, reactive } from "vue";
import { ElMessage } from "element-plus";
import { handleWarning, warningList } from "../api/warning";

const query = reactive({ riskLevel: "" });
const list = reactive({ pageNum: 1, pageSize: 10, total: 0, records: [] });

async function load() {
  const res = await warningList({ pageNum: 1, pageSize: 10, riskLevel: query.riskLevel || undefined });
  if (res.code === 0) Object.assign(list, res.data || {});
}

async function handle(id, status) {
  await handleWarning(id, { status });
  ElMessage.success("处置完成");
  await load();
}

onMounted(load);
</script>
