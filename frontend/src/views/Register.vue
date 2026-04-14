<template>
  <div class="register-container">
    <div class="register-box">
      <h1 class="title">用户注册</h1>
      <a-form
        :model="formState"
        :rules="rules"
        @finish="handleSubmit"
        layout="vertical"
      >
        <a-form-item name="username" label="用户名">
          <a-input
            v-model:value="formState.username"
            placeholder="6-20位，支持字母、数字、下划线"
            size="large"
            @blur="checkUsername"
          />
        </a-form-item>
        
        <a-form-item name="email" label="邮箱">
          <a-input
            v-model:value="formState.email"
            placeholder="请输入邮箱"
            size="large"
            @blur="checkEmail"
          />
        </a-form-item>
        
        <a-form-item name="password" label="密码">
          <a-input-password
            v-model:value="formState.password"
            placeholder="8-20位，必须包含字母、数字和特殊字符"
            size="large"
          />
        </a-form-item>
        
        <a-form-item name="confirmPassword" label="确认密码">
          <a-input-password
            v-model:value="formState.confirmPassword"
            placeholder="请再次输入密码"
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
        
        <a-form-item>
          <a-button
            type="primary"
            html-type="submit"
            :loading="loading"
            block
            size="large"
          >
            注册
          </a-button>
        </a-form-item>
        
        <div class="login-link">
          已有账号？<router-link to="/login">立即登录</router-link>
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
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  code: ''
})

const validateConfirmPassword = async (rule, value) => {
  if (value !== formState.password) {
    return Promise.reject('两次密码输入不一致')
  }
  return Promise.resolve()
}

const rules = {
  username: [
    { required: true, message: '请输入用户名' },
    { pattern: /^[a-zA-Z0-9_]{6,20}$/, message: '用户名长度6-20位，支持字母、数字、下划线' }
  ],
  email: [
    { required: true, message: '请输入邮箱' },
    { type: 'email', message: '邮箱格式不正确' }
  ],
  password: [
    { required: true, message: '请输入密码' },
    { pattern: /^(?=.*[a-zA-Z])(?=.*\d)(?=.*[!@#$%^&*()_+\-=\[\]{};':,.<>?]).{8,20}$/, message: '密码长度8-20位，必须包含字母、数字和特殊字符' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码' },
    { validator: validateConfirmPassword }
  ],
  code: [{ required: true, message: '请输入验证码' }]
}

const codeText = computed(() => {
  return countdown.value > 0 ? `${countdown.value}s后重发` : '获取验证码'
})

const codeDisabled = computed(() => {
  return countdown.value > 0 || !formState.email
})

const checkUsername = async () => {
  if (formState.username && /^[a-zA-Z0-9_]{6,20}$/.test(formState.username)) {
    try {
      await userApi.checkUsername(formState.username)
    } catch (error) {
      console.error(error)
    }
  }
}

const checkEmail = async () => {
  if (formState.email && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formState.email)) {
    try {
      await userApi.checkEmail(formState.email)
    } catch (error) {
      console.error(error)
    }
  }
}

const sendCode = async () => {
  if (!formState.email) {
    message.warning('请先输入邮箱')
    return
  }
  
  codeLoading.value = true
  try {
    await userApi.sendCode(formState.email)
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
    await userApi.register(formState)
    message.success('注册成功')
    router.push('/login')
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="less">
.register-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.register-box {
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
