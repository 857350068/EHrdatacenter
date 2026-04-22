<template>
  <el-card>
    <template #header>MySQL -> Hive 同步任务</template>
    <el-space>
      <el-button type="primary" @click="trigger">触发同步任务</el-button>
      <el-button @click="load">刷新</el-button>
    </el-space>
    <div style="margin-top: 10px">最近触发: {{ taskInfo }}</div>
    <el-table :data="list.records" style="margin-top: 12px">
      <el-table-column prop="taskCode" label="任务编码" />
      <el-table-column prop="taskType" label="类型" />
      <el-table-column prop="sourceTable" label="源表" />
      <el-table-column prop="targetTable" label="目标表" />
      <el-table-column prop="syncMode" label="同步模式" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="updatedAt" label="更新时间" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { syncTaskPage, triggerSync } from "../api/sync";

const taskInfo = ref("未触发");
const list = reactive({ pageNum: 1, pageSize: 10, total: 0, records: [] });

async function trigger() {
  const res = await triggerSync();
  if (res.code === 0) {
    taskInfo.value = `${res.data.taskCode} / ${res.data.status}`;
    ElMessage.success("同步任务已触发");
    await load();
  }
}

async function load() {
  const res = await syncTaskPage({ pageNum: 1, pageSize: 10 });
  if (res.code === 0) Object.assign(list, res.data || {});
}

onMounted(load);
</script>
