<template>
  <el-container style="height: 100vh">
    <el-aside width="220px">
      <el-menu router :default-active="$route.path">
        <el-menu-item index="/dashboard">首页看板</el-menu-item>
        <el-menu-item index="/employee">员工管理</el-menu-item>
        <el-menu-item index="/rule">规则管理</el-menu-item>
        <el-menu-item index="/model">模型管理</el-menu-item>
        <el-menu-item index="/approval">审批中心</el-menu-item>
        <el-menu-item index="/warning">预警中心</el-menu-item>
        <el-menu-item index="/report">报表中心</el-menu-item>
        <el-menu-item index="/analysis">分析中心</el-menu-item>
        <el-menu-item index="/sync">同步任务</el-menu-item>
        <el-menu-item index="/quality">数据质量</el-menu-item>
        <el-menu-item index="/log">审计日志</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="display: flex; justify-content: space-between; align-items: center">
        <div>人力资源数据中心</div>
        <div>
          {{ auth.username }}
          <el-button type="danger" link @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from "vue-router";
import { useAuthStore } from "../store/auth";

const router = useRouter();
const auth = useAuthStore();

function logout() {
  auth.clear();
  router.push("/login");
}
</script>
