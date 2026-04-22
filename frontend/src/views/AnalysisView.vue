<template>
  <el-tabs v-model="active">
    <el-tab-pane label="组织效能" name="org">
      <el-table :data="orgRows">
        <el-table-column prop="deptId" label="部门ID" />
        <el-table-column prop="employeeCount" label="人数" />
        <el-table-column prop="healthScore" label="健康分" />
      </el-table>
    </el-tab-pane>
    <el-tab-pane label="人才梯队" name="talent">
      <el-table :data="talentRows">
        <el-table-column prop="deptId" label="部门ID" />
        <el-table-column prop="totalEmployeeCount" label="总人数" />
        <el-table-column prop="onboardCount" label="在职人数" />
        <el-table-column prop="onboardRatio" label="在职占比" />
      </el-table>
    </el-tab-pane>
    <el-tab-pane label="薪酬结构" name="salary">
      <el-table :data="salaryRows">
        <el-table-column prop="deptId" label="部门ID" />
        <el-table-column prop="salaryMonth" label="月份" />
        <el-table-column prop="avgSalary" label="平均薪酬" />
        <el-table-column prop="minSalary" label="最低薪酬" />
        <el-table-column prop="maxSalary" label="最高薪酬" />
      </el-table>
    </el-tab-pane>
    <el-tab-pane label="预警分析" name="warning">
      <el-table :data="warningRows">
        <el-table-column prop="riskLevel" label="风险等级" />
        <el-table-column prop="warningCount" label="总数" />
        <el-table-column prop="openCount" label="未关闭" />
        <el-table-column prop="closedCount" label="已关闭" />
      </el-table>
    </el-tab-pane>
  </el-tabs>
</template>

<script setup>
import { onMounted, ref } from "vue";
import { orgEfficiency, salaryStructure, talentPipeline, warningAnalytics } from "../api/analytics";

const active = ref("org");
const orgRows = ref([]);
const talentRows = ref([]);
const salaryRows = ref([]);
const warningRows = ref([]);

onMounted(async () => {
  const org = await orgEfficiency();
  if (org.code === 0) orgRows.value = org.data || [];

  const talent = await talentPipeline();
  if (talent.code === 0) talentRows.value = talent.data || [];

  const salary = await salaryStructure();
  if (salary.code === 0) salaryRows.value = salary.data || [];

  const warning = await warningAnalytics();
  if (warning.code === 0) warningRows.value = warning.data || [];
});
</script>
