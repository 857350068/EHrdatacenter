<template>
  <div style="height: 100vh; display: flex; align-items: center; justify-content: center; background: #f5f7fa">
    <el-card style="width: 420px">
      <template #header>登录</template>
      <el-form label-width="70">
        <el-form-item label="用户名">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.realName" placeholder="注册时使用" />
        </el-form-item>
      </el-form>
      <el-button type="primary" :loading="loading" @click="onSubmit">登录</el-button>
      <el-button style="margin-left: 10px" @click="onRegister">注册</el-button>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import { useRouter } from "vue-router";
import { login, register } from "../api/auth";
import { useAuthStore } from "../store/auth";

const router = useRouter();
const auth = useAuthStore();
const loading = ref(false);
const form = reactive({
  username: "admin",
  password: "123456",
  realName: "演示用户"
});

async function onSubmit() {
  loading.value = true;
  try {
    const res = await login(form);
    if (res.code !== 0) {
      ElMessage.error(res.message || "登录失败");
      return;
    }
    auth.setAuth({
      accessToken: res.data.accessToken,
      refreshToken: res.data.refreshToken,
      username: res.data.username
    });
    ElMessage.success("登录成功");
    router.push("/dashboard");
  } catch (error) {
    ElMessage.error("登录请求失败");
  } finally {
    loading.value = false;
  }
}

async function onRegister() {
  try {
    const res = await register({
      username: form.username,
      password: form.password,
      realName: form.realName || form.username
    });
    if (res.code === 0) ElMessage.success("注册成功，请登录");
    else ElMessage.error(res.message || "注册失败");
  } catch (error) {
    ElMessage.error("注册请求失败");
  }
}
</script>
