<template>
  <div class="login-container">
    <div class="login-box">
      <h1 class="title">用户登录</h1>
      <a-form
        :model="formState"
        :rules="rules"
        @finish="handleSubmit"
        layout="vertical"
      >
        <a-form-item name="account" label="用户名/邮箱">
          <a-input
            v-model:value="formState.account"
            placeholder="请输入用户名或邮箱"
            size="large"
          />
        </a-form-item>
        
        <a-form-item name="password" label="密码">
          <a-input-password
            v-model:value="formState.password"
            placeholder="请输入密码"
            size="large"
          />
        </a-form-item>
        
        <a-form-item>
          <div class="form-options">
            <a-checkbox v-model:checked="formState.rememberMe">记住密码</a-checkbox>
            <router-link to="/reset-password" class="forgot-link">忘记密码</router-link>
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
            登录
          </a-button>
        </a-form-item>
        
        <div class="register-link">
          没有账号？<router-link to="/register">立即注册</router-link>
        </div>
      </a-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { userApi } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const formState = reactive({
  account: '',
  password: '',
  rememberMe: false
})

const rules = {
  account: [{ required: true, message: '请输入用户名或邮箱' }],
  password: [{ required: true, message: '请输入密码' }]
}

const handleSubmit = async () => {
  loading.value = true
  try {
    const res = await userApi.login(formState)
    userStore.setToken(res.data.token)
    userStore.setUserInfo(res.data)
    message.success('登录成功')
    router.push('/')
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="less">
.login-container {
  width: 100%;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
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

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.forgot-link {
  color: #1890ff;
  cursor: pointer;
  
  &:hover {
    color: #40a9ff;
  }
}

.register-link {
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
