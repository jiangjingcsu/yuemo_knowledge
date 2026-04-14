<template>
  <div class="reset-password-container">
    <div class="reset-password-box">
      <h1 class="title">重置密码</h1>
      <a-form
        :model="formState"
        :rules="rules"
        @finish="handleSubmit"
        layout="vertical"
      >
        <a-form-item name="email" label="邮箱">
          <a-input
            v-model:value="formState.email"
            placeholder="请输入您的注册邮箱"
            size="large"
          />
        </a-form-item>
        
        <a-form-item name="code" label="验证码">
          <div class="code-input">
            <a-input
              v-model:value="formState.code"
              placeholder="请输入验证码"
              size="large"
            />
            <a-button
              type="primary"
              :disabled="codeDisabled"
              :loading="codeLoading"
              @click="sendCode"
              size="large"
            >
              {{ codeText }}
            </a-button>
          </div>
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
          <a-button
            type="primary"
            html-type="submit"
            :loading="loading"
            block
            size="large"
          >
            重置密码
          </a-button>
        </a-form-item>
        
        <div class="login-link">
          <router-link to="/login">返回登录</router-link>
        </div>
      </a-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { userApi } from '@/api'

const router = useRouter()

const loading = ref(false)
const codeLoading = ref(false)
const countdown = ref(0)

const formState = reactive({
  email: '',
  code: '',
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
  email: [
    { required: true, message: '请输入邮箱' },
    { type: 'email', message: '邮箱格式不正确' }
  ],
  code: [{ required: true, message: '请输入验证码' }],
  newPassword: [
    { required: true, message: '请输入新密码' },
    { pattern: /^(?=.*[a-zA-Z])(?=.*\d)(?=.*[!@#$%^&*()_+\-=\[\]{};':,.<>?]).{8,20}$/, message: '密码长度8-20位，必须包含字母、数字和特殊字符' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码' },
    { validator: validateConfirmPassword }
  ]
}

const codeText = computed(() => {
  return countdown.value > 0 ? `${countdown.value}s后重发` : '获取验证码'
})

const codeDisabled = computed(() => {
  return countdown.value > 0 || !formState.email
})

const sendCode = async () => {
  if (!formState.email) {
    message.warning('请先输入邮箱')
    return
  }
  
  codeLoading.value = true
  try {
    await userApi.sendResetCode(formState.email)
    message.success('验证码已发送至您的邮箱，请及时查看')
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (error) {
    console.error(error)
  } finally {
    codeLoading.value = false
  }
}

const handleSubmit = async () => {
  loading.value = true
  try {
    await userApi.resetPassword(
      formState.email,
      formState.code,
      formState.newPassword,
      formState.confirmPassword
    )
    message.success('密码重置成功，请使用新密码登录')
    router.push('/login')
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="less">
.reset-password-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.reset-password-box {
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

.code-input {
  display: flex;
  gap: 12px;
  
  .ant-input {
    flex: 1;
  }
}

.login-link {
  text-align: center;
  margin-top: 16px;
  color: #666;
  
  a {
    color: #1890ff;
    
    &:hover {
      color: #40a9ff;
    }
  }
}
</style>
