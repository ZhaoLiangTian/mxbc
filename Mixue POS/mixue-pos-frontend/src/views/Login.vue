<template>
  <div class="login-container">
    <el-card class="login-card">
      <h2>蜜雪点单系统</h2>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="管理员登录" name="admin">
          <el-form :model="form" label-width="80px">
            <el-form-item label="账号">
              <el-input v-model="form.username" placeholder="请输入管理员账号" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleLogin('admin')" :loading="loading">登录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="店员登录" name="clerk">
          <el-form :model="form" label-width="80px">
            <el-form-item label="账号">
              <el-input v-model="form.username" placeholder="请输入店员账号" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleLogin('clerk')" :loading="loading">登录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getPublicKey, adminLogin, clerkLogin } from '@/api/auth'
import { ElMessage } from 'element-plus'
import JSEncrypt from 'jsencrypt'

const router = useRouter()
const userStore = useUserStore()

const activeTab = ref('user')
const loading = ref(false)
const form = ref({
  username: '',
  password: ''
})

const handleLogin = async (type) => {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }

  loading.value = true
  try {
    // 获取公钥
    const publicKey = await getPublicKey()
    
    // RSA 加密密码
    const encrypt = new JSEncrypt()
    encrypt.setPublicKey(publicKey.data.publicKey)
    const encryptedPassword = encrypt.encrypt(form.value.password)

    // 登录
    let res
    if (type === 'admin') {
      res = await adminLogin({ username: form.value.username, password: encryptedPassword })
    } else {
      res = await clerkLogin({ username: form.value.username, password: encryptedPassword })
    }

    userStore.setToken(res.data.token)
    userStore.setUserInfo(res.data)
    
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #f5f7fa;
}
.login-card {
  width: 450px;
}
h2 {
  text-align: center;
  margin-bottom: 30px;
}
</style>
