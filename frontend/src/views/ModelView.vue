<template>
  <el-card>
    <template #header>模型管理</template>
    <el-table :data="list.records">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="modelCode" label="模型编码" />
      <el-table-column prop="modelName" label="模型名称" />
      <el-table-column prop="versionNo" label="版本" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作">
        <template #default="{ row }">
          <el-button link type="success" @click="activate(row)">激活</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, reactive } from "vue";
import { ElMessage } from "element-plus";
import { activateModel, modelPage } from "../api/model";

const list = reactive({ pageNum: 1, pageSize: 10, total: 0, records: [] });

async function load() {
  const res = await modelPage({ pageNum: 1, pageSize: 10 });
  if (res.code === 0) Object.assign(list, res.data || {});
}

async function activate(row) {
  await activateModel({ modelCode: row.modelCode, versionNo: row.versionNo });
  ElMessage.success("模型已激活");
  await load();
}

onMounted(load);
</script>
