<template>
  <el-card>
    <el-space>
      <el-input v-model="query.keyword" placeholder="姓名或工号" style="width: 220px" />
      <el-select v-model="query.employmentStatus" placeholder="状态" clearable style="width: 140px">
        <el-option label="在职" value="ONBOARD" />
        <el-option label="离职" value="LEAVE" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openCreate">新增员工</el-button>
      <el-button type="warning" @click="importDemo">模拟导入</el-button>
    </el-space>
    <el-table :data="list.records" style="margin-top: 12px">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="empNo" label="工号" />
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="deptId" label="部门ID" />
      <el-table-column prop="employmentStatus" label="状态" />
      <el-table-column label="操作" width="320">
        <template #default="{ row }">
          <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="leave(row)">离职</el-button>
          <el-button type="success" link @click="openRegularize(row)">转正</el-button>
          <el-button type="warning" link @click="openTransfer(row)">调岗</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="dialog.visible" title="员工信息" width="520px">
    <el-form label-width="100">
      <el-form-item label="工号"><el-input v-model="dialog.form.empNo" /></el-form-item>
      <el-form-item label="姓名"><el-input v-model="dialog.form.name" /></el-form-item>
      <el-form-item label="部门ID"><el-input v-model.number="dialog.form.deptId" /></el-form-item>
      <el-form-item label="岗位ID"><el-input v-model.number="dialog.form.positionId" /></el-form-item>
      <el-form-item label="入职日期"><el-input v-model="dialog.form.hireDate" placeholder="2026-04-22" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialog.visible = false">取消</el-button>
      <el-button type="primary" @click="submit">保存</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="regularizeDialog.visible" title="发起转正审批" width="520px">
    <el-form label-width="100">
      <el-form-item label="预计转正日"><el-input v-model="regularizeDialog.form.expectedDate" /></el-form-item>
      <el-form-item label="说明"><el-input v-model="regularizeDialog.form.note" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="regularizeDialog.visible = false">取消</el-button>
      <el-button type="primary" @click="submitRegularize">提交审批</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="transferDialog.visible" title="发起调岗审批" width="520px">
    <el-form label-width="100">
      <el-form-item label="新部门ID"><el-input v-model.number="transferDialog.form.newDeptId" /></el-form-item>
      <el-form-item label="新岗位ID"><el-input v-model.number="transferDialog.form.newPositionId" /></el-form-item>
      <el-form-item label="生效日期"><el-input v-model="transferDialog.form.effectiveDate" /></el-form-item>
      <el-form-item label="原因"><el-input v-model="transferDialog.form.reason" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="transferDialog.visible = false">取消</el-button>
      <el-button type="primary" @click="submitTransferApply">提交审批</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive } from "vue";
import { ElMessage } from "element-plus";
import { createEmployee, employeePage, importEmployees, leaveEmployee, submitRegularization, submitTransfer, updateEmployee } from "../api/employee";

const query = reactive({ keyword: "", employmentStatus: "" });
const list = reactive({ pageNum: 1, pageSize: 10, total: 0, records: [] });
const dialog = reactive({
  visible: false,
  form: { id: null, empNo: "", name: "", deptId: 1, positionId: 1, hireDate: "2026-04-22", employmentStatus: "ONBOARD" }
});
const regularizeDialog = reactive({ visible: false, employeeId: null, form: { expectedDate: "2026-04-30", note: "" } });
const transferDialog = reactive({ visible: false, employeeId: null, form: { newDeptId: 2, newPositionId: 2, effectiveDate: "2026-04-30", reason: "" } });

function resetForm() {
  dialog.form = { id: null, empNo: "", name: "", deptId: 1, positionId: 1, hireDate: "2026-04-22", employmentStatus: "ONBOARD" };
}

function openCreate() {
  resetForm();
  dialog.visible = true;
}

function openEdit(row) {
  dialog.form = { ...row, hireDate: row.hireDate || "2026-04-22", positionId: row.positionId || 1 };
  dialog.visible = true;
}

async function submit() {
  const payload = { ...dialog.form };
  if (payload.id) await updateEmployee(payload.id, payload);
  else await createEmployee(payload);
  dialog.visible = false;
  ElMessage.success("保存成功");
  await load();
}

async function leave(row) {
  await leaveEmployee(row.id);
  ElMessage.success("已处理离职");
  await load();
}

function openRegularize(row) {
  regularizeDialog.employeeId = row.id;
  regularizeDialog.visible = true;
}

function openTransfer(row) {
  transferDialog.employeeId = row.id;
  transferDialog.visible = true;
}

async function submitRegularize() {
  await submitRegularization(regularizeDialog.employeeId, regularizeDialog.form);
  regularizeDialog.visible = false;
  ElMessage.success("转正审批已提交");
}

async function submitTransferApply() {
  await submitTransfer(transferDialog.employeeId, transferDialog.form);
  transferDialog.visible = false;
  ElMessage.success("调岗审批已提交");
}

async function load() {
  const res = await employeePage({ pageNum: 1, pageSize: 10, keyword: query.keyword || undefined, employmentStatus: query.employmentStatus || undefined });
  if (res.code === 0) Object.assign(list, res.data || {});
}

async function importDemo() {
  const rows = [
    { empNo: `E${Date.now()}`, name: "导入员工A", deptId: 3, positionId: 3, hireDate: "2026-04-22" },
    { empNo: `E${Date.now() + 1}`, name: "导入员工B", deptId: 2, positionId: 2, hireDate: "2026-04-22" }
  ];
  const res = await importEmployees(rows);
  if (res.code === 0) {
    ElMessage.success(`导入完成: 成功${res.data.successCount}, 失败${res.data.failCount}`);
    await load();
  }
}

onMounted(load);
</script>
