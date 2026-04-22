<template>
  <el-card>
    <template #header>审计日志</template>
    <el-table :data="list.records">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="moduleName" label="模块" />
      <el-table-column prop="operationType" label="操作类型" />
      <el-table-column prop="operationDesc" label="描述" />
      <el-table-column prop="operatorName" label="操作人" />
      <el-table-column prop="createdAt" label="时间" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, reactive } from "vue";
import { operationLogPage } from "../api/system";

const list = reactive({ pageNum: 1, pageSize: 10, total: 0, records: [] });

onMounted(async () => {
  const res = await operationLogPage({ pageNum: 1, pageSize: 10 });
  if (res.code === 0) Object.assign(list, res.data || {});
});
</script>
