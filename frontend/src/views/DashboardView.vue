<template>
  <el-row :gutter="16">
    <el-col :span="6"><el-card>在职人数: {{ overview.totalEmployees }}</el-card></el-col>
    <el-col :span="6"><el-card>本月入职: {{ overview.onboardThisMonth }}</el-card></el-col>
    <el-col :span="6"><el-card>本月离职: {{ overview.leaveThisMonth }}</el-card></el-col>
    <el-col :span="6"><el-card>离职率: {{ overview.turnoverRate }}</el-card></el-col>
  </el-row>
</template>

<script setup>
import { onMounted, reactive } from "vue";
import { dashboardOverview } from "../api/analytics";

const overview = reactive({
  totalEmployees: 0,
  onboardThisMonth: 0,
  leaveThisMonth: 0,
  turnoverRate: 0
});

onMounted(async () => {
  const res = await dashboardOverview();
  if (res.code === 0) Object.assign(overview, res.data || {});
});
</script>
