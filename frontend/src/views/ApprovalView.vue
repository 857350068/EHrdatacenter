<template>
  <el-card>
    <template #header>审批中心</template>
    <el-table :data="list.records">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="businessType" label="业务类型" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="createdAt" label="提交时间" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button link type="success" @click="decide(row.id, 'APPROVED')">通过</el-button>
          <el-button link type="danger" @click="decide(row.id, 'REJECTED')">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, reactive } from "vue";
import { ElMessage } from "element-plus";
import { approvalPage, decideApproval } from "../api/approval";

const list = reactive({ pageNum: 1, pageSize: 10, total: 0, records: [] });

async function load() {
  const res = await approvalPage({ pageNum: 1, pageSize: 10 });
  if (res.code === 0) Object.assign(list, res.data || {});
}

async function decide(id, action) {
  await decideApproval(id, { action, note: action === "APPROVED" ? "审批通过" : "审批驳回" });
  ElMessage.success("审批处理成功");
  await load();
}

onMounted(load);
</script>
