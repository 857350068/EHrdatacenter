<template>
  <el-card>
    <el-space>
      <el-button type="primary" @click="run">执行巡检</el-button>
      <el-button @click="load">刷新</el-button>
    </el-space>
    <el-table :data="list.records" style="margin-top: 12px">
      <el-table-column prop="taskCode" label="任务编码" />
      <el-table-column prop="statDate" label="统计日期" />
      <el-table-column prop="completeRate" label="完整率" />
      <el-table-column prop="uniqueRate" label="唯一率" />
      <el-table-column prop="consistencyRate" label="一致性" />
      <el-table-column prop="timelinessRate" label="及时性" />
      <el-table-column prop="issueCount" label="问题数" />
      <el-table-column prop="status" label="状态" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, reactive } from "vue";
import { ElMessage } from "element-plus";
import { qualityTaskPage, runQualityTask } from "../api/quality";

const list = reactive({ pageNum: 1, pageSize: 10, total: 0, records: [] });

async function load() {
  const res = await qualityTaskPage({ pageNum: 1, pageSize: 10 });
  if (res.code === 0) Object.assign(list, res.data || {});
}

async function run() {
  await runQualityTask();
  ElMessage.success("巡检任务已执行");
  await load();
}

onMounted(load);
</script>
