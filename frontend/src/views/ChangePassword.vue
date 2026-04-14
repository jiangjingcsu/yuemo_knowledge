<template>
  <div class="change-password-container">
    <div class="change-password-box">
      <h1 class="title">修改密码</h1>
      <a-form
        :model="formState"
        :rules="rules"
        @finish="handleSubmit"
        layout="vertical"
      >
        <a-form-item name="oldPassword" label="原密码">
          <a-input-password
            v-model:value="formState.oldPassword"
            placeholder="请输入原密码"
            size="large"
          />
        </a-form-item>
        
        <a-form-item name="newPassword" label="新密码">
          <a-input-password
            v-model:value="formState.newPassword"
            placeholder="8-20位，必须包含字母、数字和特殊字符"
            size="large"
          />
        </a-form-item>
        
        <a-form-item name="confirmPassword" label="确认新密码">
          <a-input-password
            v-model:value="formState.confirmPassword"
            placeholder="请再次输入新密码"
            size="large"
          />
        </a-form-item>
        
        <a-form-item>
          <a-space>
            <a-button type="primary" html-type="submit" :loading="loading" size="large">
              确认修改
            </a-button>
            <a-button @click="handleCancel" size="large">
              取消
            </a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { userApi } from '@/api'

const router = useRouter()

const loading = ref(false)

const formState = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = async (rule, value) => {
  if (value !== formState.newPassword) {
    return Promise.reject('两次密码输入不一致')
  }
  return Promise.resolve()
}

const rules = {
  oldPassword: [{ required: true, message: '请输入原密码' }],
  newPassword: [
    { required: true, message: '请输入新密码' },
    { pattern: /^(?=.*[a-zA-Z])(?=.*\d)(?=.*[!@#$%^&*()_+\-=\[\]{};':,.<>?]).{8,20}$/, message: '密码长度8-20位，必须包含字母、数字和特殊字符' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码' },
    { validator: validateConfirmPassword }
  ]
}

const handleSubmit = async () => {
  loading.value = true
  try {
    await userApi.changePassword(
      formState.oldPassword,
      formState.newPassword,
      formState.confirmPassword
    )
    message.success('密码修改成功，请使用新密码重新登录')
    router.push('/login')
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleCancel = () => {
  router.push('/')
}
</script>

<style scoped lang="less">
.change-password-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.change-password-box {
  width: 400px;
  padding: 40px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-size: 24px;
}
</style>
