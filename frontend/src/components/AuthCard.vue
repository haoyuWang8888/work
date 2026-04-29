<script setup lang="ts">
import { reactive, ref } from 'vue'
import { getErrorMessage, login, register } from '../api'
import { clearAuthToken, setAuthToken } from '../api/http'
import type { User } from '../types'

const props = defineProps<{
  currentUser: User | null
}>()

const emit = defineEmits<{
  (event: 'authenticated', user: User): void
  (event: 'logout'): void
}>()

const mode = ref<'login' | 'register'>('login')
const busy = ref(false)
const errorText = ref('')
const loginForm = reactive({
  account: '',
  password: ''
})
const registerForm = reactive({
  accountType: 'PHONE' as 'PHONE' | 'EMAIL',
  account: '',
  password: ''
})

async function submitLogin() {
  busy.value = true
  errorText.value = ''
  try {
    const payload = await login(loginForm)
    setAuthToken(payload.token)
    emit('authenticated', payload.user)
  } catch (error) {
    clearAuthToken()
    errorText.value = getErrorMessage(error)
  } finally {
    busy.value = false
  }
}

async function submitRegister() {
  busy.value = true
  errorText.value = ''
  try {
    const payload = await register(registerForm)
    setAuthToken(payload.token)
    emit('authenticated', payload.user)
  } catch (error) {
    clearAuthToken()
    errorText.value = getErrorMessage(error)
  } finally {
    busy.value = false
  }
}

function logout() {
  clearAuthToken()
  emit('logout')
}
</script>

<template>
  <section class="panel auth-panel">
    <div class="panel-head">
      <div>
        <h2>账号中心</h2>
        <p>{{ props.currentUser ? '当前登录信息' : '登录或注册后即可管理就诊人与预约' }}</p>
      </div>
    </div>

    <div v-if="props.currentUser" class="current-user">
      <div class="kv">
        <span>账号</span>
        <strong>{{ props.currentUser.account }}</strong>
      </div>
      <div class="kv">
        <span>类型</span>
        <strong>{{ props.currentUser.accountType === 'PHONE' ? '手机号' : '邮箱' }}</strong>
      </div>
      <div class="kv">
        <span>角色</span>
        <strong>{{ props.currentUser.role === 'ADMIN' ? '管理员' : '患者' }}</strong>
      </div>
      <button class="primary ghost" @click="logout">退出登录</button>
    </div>

    <div v-else>
      <div class="switcher">
        <button :class="{ active: mode === 'login' }" @click="mode = 'login'">登录</button>
        <button :class="{ active: mode === 'register' }" @click="mode = 'register'">注册</button>
      </div>

      <form v-if="mode === 'login'" class="form-grid" @submit.prevent="submitLogin">
        <label>
          <span>账号</span>
          <input v-model.trim="loginForm.account" placeholder="手机号或邮箱" />
        </label>
        <label>
          <span>密码</span>
          <input v-model="loginForm.password" type="password" placeholder="请输入密码" />
        </label>
        <button class="primary" :disabled="busy">{{ busy ? '登录中...' : '登录' }}</button>
      </form>

      <form v-else class="form-grid" @submit.prevent="submitRegister">
        <label>
          <span>注册类型</span>
          <select v-model="registerForm.accountType">
            <option value="PHONE">手机号</option>
            <option value="EMAIL">邮箱</option>
          </select>
        </label>
        <label>
          <span>账号</span>
          <input v-model.trim="registerForm.account" placeholder="请输入账号" />
        </label>
        <label>
          <span>密码</span>
          <input v-model="registerForm.password" type="password" placeholder="至少 6 位" />
        </label>
        <button class="primary" :disabled="busy">{{ busy ? '注册中...' : '注册并登录' }}</button>
      </form>

      <p v-if="errorText" class="error-text">{{ errorText }}</p>
      <div class="tips">
        <div>管理员演示账号：`admin@example.com / Admin123!`</div>
      </div>
    </div>
  </section>
</template>
