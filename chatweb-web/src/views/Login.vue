<!--
  文件：chatweb-web/src/views/Login.vue
  作用：登录/注册页面。左侧品牌区，右侧登录、注册两个 tab。
  ----------------------------------------------------------------------------
  技术栈说明（通俗版）：
    登录/注册成功后，后端返回 { token, user }。
    前端把 token 存进 Pinia + localStorage，之后 axios 拦截器会自动带上它；
    然后跳转到 /chat 主页面。这样实现了"登录态"。
-->
<template>
  <div class="login-page">
    <!-- 左：品牌区 -->
    <div class="brand">
      <h1>聊天网站</h1>
      <p>和朋友聊天、建群、分享音乐，一个网站全搞定。</p>
    </div>

    <!-- 右：登录/注册表单 -->
    <div class="panel">
      <el-card class="card">
        <el-tabs v-model="tab" stretch>
          <!-- 登录 -->
          <el-tab-pane label="登录" name="login">
            <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" label-width="0" @keyup.enter="doLogin">
              <el-form-item prop="account">
                <el-input v-model="loginForm.account" placeholder="账号（十位数字）" size="large">
                  <template #prefix><el-icon><User /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-form-item prop="password">
                <el-input v-model="loginForm.password" type="password" placeholder="密码" show-password size="large">
                  <template #prefix><el-icon><Lock /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="doLogin">
                登录
              </el-button>
            </el-form>
          </el-tab-pane>

          <!-- 注册 -->
          <el-tab-pane label="注册" name="register">
            <el-form ref="regFormRef" :model="regForm" :rules="regRules" label-width="0" @keyup.enter="doRegister">
              <el-form-item prop="nickname">
                <el-input v-model="regForm.nickname" placeholder="昵称（1-20字）" size="large">
                  <template #prefix><el-icon><User /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-form-item prop="gender">
                <el-radio-group v-model="regForm.gender">
                  <el-radio :label="0">未知</el-radio>
                  <el-radio :label="1">男</el-radio>
                  <el-radio :label="2">女</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item prop="password">
                <el-input v-model="regForm.password" type="password" placeholder="密码（6-20位）" show-password size="large">
                  <template #prefix><el-icon><Lock /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-form-item prop="confirmPassword">
                <el-input v-model="regForm.confirmPassword" type="password" placeholder="确认密码" show-password size="large">
                  <template #prefix><el-icon><Lock /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-button type="success" size="large" style="width:100%" :loading="loading" @click="doRegister">
                注册并登录
              </el-button>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { login, register } from '../api/auth'
import { useUserStore } from '../stores/user'
import { useChatStore } from '../stores/chat'

const router = useRouter()
const userStore = useUserStore()
const chatStore = useChatStore()

const tab = ref('login')
const loading = ref(false)

const loginFormRef = ref(null)
const regFormRef = ref(null)

const loginForm = ref({ account: '', password: '' })
const regForm = ref({ nickname: '', gender: 0, password: '', confirmPassword: '' })

const loginRules = {
  account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const regRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 1, max: 20, message: '昵称长度需在1-20字之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需在6-20位之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, cb) => {
        if (value !== regForm.value.password) cb(new Error('两次输入的密码不一致'))
        else cb()
      },
      trigger: 'blur'
    }
  ]
}

async function doLogin() {
  await loginFormRef.value.validate()
  loading.value = true
  try {
    const data = await login(loginForm.value)
    userStore.setLogin(data.token, data.user)
    chatStore.reset()   // 清空上一个账号遗留的聊天数据
    ElMessage.success('登录成功')
    router.push('/chat')
  } finally {
    loading.value = false
  }
}

async function doRegister() {
  await regFormRef.value.validate()
  loading.value = true
  try {
    const data = await register(regForm.value)
    userStore.setLogin(data.token, data.user)
    chatStore.reset()   // 清空上一个账号遗留的聊天数据
    // 注册成功弹窗告知生成的账号（很重要，用户要用它登录）
    await ElMessageBox.alert(`注册成功！你的账号是 ${data.user.account}，请牢记。`, '注册成功', {
      confirmButtonText: '知道了'
    })
    router.push('/chat')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100%;
  display: flex;
  background: linear-gradient(135deg, #409eff 0%, #2b6cb0 100%);
}
.brand {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #fff;
}
.brand h1 {
  font-size: 48px;
  margin-bottom: 16px;
}
.brand p {
  font-size: 18px;
  opacity: 0.9;
}
.panel {
  width: 440px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.card {
  width: 100%;
  border-radius: 12px;
}
</style>
