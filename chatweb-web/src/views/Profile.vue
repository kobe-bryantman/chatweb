<!--
  文件：chatweb-web/src/views/Profile.vue
  作用：个人信息页面：查看/编辑头像、昵称、性别、个人介绍。
  ----------------------------------------------------------------------------
  说明：账号是系统生成的十位数字，只读不可修改（需求要求）。
-->
<template>
  <div class="profile">
    <el-card class="card">
      <template #header>个人信息</template>

      <div class="avatar-area">
        <el-upload :auto-upload="false" :show-file-list="false" accept=".jpg,.jpeg,.png,.gif,.webp" :on-change="onAvatarChange">
          <el-avatar :size="80" :src="form.avatar || undefined">
            {{ (form.nickname || '?').charAt(0) }}
          </el-avatar>
        </el-upload>
        <div class="tip">点击头像更换（jpg/png/gif/webp，≤5MB）</div>
      </div>

      <el-form :model="form" label-width="80px" class="form">
        <el-form-item label="账号">
          <el-input :model-value="form.account" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" maxlength="20" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio :label="0">未知</el-radio>
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="个人介绍">
          <el-input v-model="form.intro" type="textarea" :rows="3" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { updateMe, uploadAvatar } from '../api/user'

const userStore = useUserStore()
const form = ref({ id: null, account: '', nickname: '', avatar: '', gender: 0, intro: '' })
const saving = ref(false)

onMounted(() => {
  const u = userStore.user
  if (u) {
    form.value = { ...u }
  }
})

async function onAvatarChange(file) {
  const raw = file.raw
  if (raw.size > 5 * 1024 * 1024) {
    ElMessage.warning('头像不能超过 5MB')
    return
  }
  const url = await uploadAvatar(raw)
  form.value.avatar = url
  // 立即更新全局用户信息，让左侧栏头像同步刷新
  userStore.setUser({ ...userStore.user, avatar: url })
  ElMessage.success('头像已更新')
}

async function save() {
  if (!form.value.nickname.trim()) {
    ElMessage.warning('昵称不能为空')
    return
  }
  saving.value = true
  try {
    const updated = await updateMe({
      nickname: form.value.nickname,
      intro: form.value.intro,
      gender: form.value.gender
    })
    userStore.setUser({ ...userStore.user, ...updated })
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.profile {
  height: 100%;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  justify-content: center;
}
.card {
  width: 520px;
  height: fit-content;
}
.avatar-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
}
.tip {
  font-size: 12px;
  color: #909399;
}
.form {
  margin-top: 8px;
}
</style>
