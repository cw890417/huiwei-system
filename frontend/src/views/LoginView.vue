<!--
  LoginView.vue - 登录页面
  设计参考 reliant-inventory-pro：
  - 全屏居中 + 两个模糊背景装饰圆（右上蓝、左下紫）
  - 白色卡片 max-w-[440px] rounded-2xl shadow-sm p-8
  - 圆形品牌图标 (bg-blue-600) + 标题 (text-blue-700) + 副标题
  - 全圆角输入框带左侧图标 + 标签 + 忘记密码
  - 全宽主按钮 + 分割线 + 新用户引导
  - 入场动画 fadeIn + slideUp
-->
<template>
  <main class="login-page">
    <!-- 背景装饰 -->
    <div class="login-bg">
      <div class="login-bg__circle login-bg__circle--top" />
      <div class="login-bg__circle login-bg__circle--bottom" />
    </div>

    <!-- 登录卡片 (带入场动画) -->
    <div ref="cardRef" class="login-card" :class="{ 'login-card--visible': visible }">
      <!-- 品牌区 -->
      <div class="login-brand">
        <div class="login-brand__icon">
          <el-icon :size="24"><Grid /></el-icon>
        </div>
        <h1 class="login-brand__title">回为内部数据系统</h1>
        <p class="login-brand__subtitle">社区团购全流程管理平台</p>
      </div>

      <!-- 表单 -->
      <form class="login-form" @submit.prevent="handleLogin">
        <!-- 用户名 -->
        <div class="login-field">
          <label class="login-field__label">用户名</label>
          <div class="login-field__wrap">
            <el-icon :size="18" class="login-field__icon"><User /></el-icon>
            <input
              v-model="form.username"
              class="login-field__input"
              type="text"
              placeholder="请输入用户名"
              autocomplete="username"
            />
          </div>
        </div>

        <!-- 密码 -->
        <div class="login-field">
          <div class="login-field__label-row">
            <label class="login-field__label">密码</label>
            <a class="login-field__forgot" href="javascript:void(0)">忘记密码？</a>
          </div>
          <div class="login-field__wrap">
            <el-icon :size="18" class="login-field__icon"><Lock /></el-icon>
            <input
              v-model="form.password"
              class="login-field__input"
              :type="showPwd ? 'text' : 'password'"
              placeholder="请输入密码"
              autocomplete="current-password"
            />
            <button type="button" class="login-field__toggle" @click="showPwd = !showPwd">
              <el-icon :size="18"><View v-if="!showPwd" /><Hide v-else /></el-icon>
            </button>
          </div>
        </div>

        <!-- 按钮区 -->
        <div class="login-actions">
          <button type="submit" class="login-btn login-btn--primary" :disabled="loading">
            {{ loading ? '登录中...' : '登录' }}
          </button>

          <div class="login-divider">
            <span class="login-divider__line" />
            <span class="login-divider__text">新用户？</span>
            <span class="login-divider__line" />
          </div>

          <button type="button" class="login-btn login-btn--outline" disabled>
            暂无开放注册
          </button>
        </div>
      </form>
    </div>

    <!-- 页脚 -->
    <footer class="login-footer">回为数据 &copy; 2026</footer>
  </main>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '@/api/auth'

const router = useRouter()
const loading = ref(false)
const showPwd = ref(false)
const visible = ref(false)
const cardRef = ref<HTMLElement>()

/** 表单数据 */
const form = reactive({ username: '', password: '' })

/** 入场动画触发 */
onMounted(() => {
  requestAnimationFrame(() => { visible.value = true })
})

/** 登录处理 */
async function handleLogin() {
  if (loading.value) return
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res: any = await authApi.login(form.username, form.password)
    localStorage.setItem('token', res.token)
    localStorage.setItem('user', JSON.stringify({
      realName: res.user.realName,
      role: res.user.role,
      tenantId: res.user.tenantId,
      roleId: res.user.roleId
    }))
    if (res.expiryWarning) {
      ElMessage.warning(res.expiryWarning)
    }
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch {
    // 拦截器已弹出具体错误消息，此处不再重复提示
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* ===== 页面 ===== */
.login-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f7f9fb;
  position: relative;
  overflow: hidden;
  padding: 16px;
}

/* ===== 背景装饰圆 ===== */
.login-bg {
  position: absolute;
  inset: 0;
  opacity: 0.05;
  pointer-events: none;
  z-index: 0;
}

.login-bg__circle {
  position: absolute;
  border-radius: 50%;
  filter: blur(120px);
}

.login-bg__circle--top {
  width: 40%;
  height: 40%;
  background: #0053db;
  top: -10%;
  right: -10%;
}

.login-bg__circle--bottom {
  width: 30%;
  height: 30%;
  background: #7c3aed;
  bottom: -10%;
  left: -10%;
}

/* ===== 卡片 ===== */
.login-card {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 440px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
  padding: 40px;
  opacity: 0;
  transform: translateY(20px);
  transition: opacity 0.4s ease, transform 0.4s ease;
}

.login-card--visible {
  opacity: 1;
  transform: translateY(0);
}

/* ===== 品牌区 ===== */
.login-brand {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  margin-bottom: 32px;
}

.login-brand__icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #2563eb;
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.login-brand__title {
  font-size: 24px;
  font-weight: 700;
  color: #004ac6;
  letter-spacing: -0.02em;
}

.login-brand__subtitle {
  font-size: 14px;
  color: #6b7280;
  margin-top: 4px;
}

/* ===== 表单 ===== */
.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* ===== 字段 ===== */
.login-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.login-field__label-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 4px;
}

.login-field__label {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.login-field__forgot {
  font-size: 12px;
  color: #2563eb;
  text-decoration: none;
}

.login-field__forgot:hover {
  text-decoration: underline;
}

.login-field__wrap {
  position: relative;
  display: flex;
  align-items: center;
}

.login-field__icon {
  position: absolute;
  left: 16px;
  color: #9ca3af;
  pointer-events: none;
  z-index: 1;
}

.login-field__input {
  width: 100%;
  height: 42px;
  padding: 0 44px;
  border: 1px solid #e5e7eb;
  border-radius: 9999px;
  background: #ffffff;
  font-size: 14px;
  color: #111827;
  outline: none;
  transition: all 0.15s ease;
}

.login-field__input::placeholder {
  color: #d1d5db;
}

.login-field__input:focus {
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.15);
}

.login-field__toggle {
  position: absolute;
  right: 16px;
  display: flex;
  align-items: center;
  border: none;
  background: transparent;
  color: #9ca3af;
  cursor: pointer;
  padding: 0;
}

.login-field__toggle:hover {
  color: #6b7280;
}

/* ===== 按钮区 ===== */
.login-actions {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-top: 8px;
}

.login-btn {
  height: 44px;
  border-radius: 9999px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.15s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.login-btn:active {
  transform: scale(0.98);
}

/* 主按钮 */
.login-btn--primary {
  width: 100%;
  border: none;
  background: #2563eb;
  color: #ffffff;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.25);
}

.login-btn--primary:hover {
  background: #1d4ed8;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.35);
}

.login-btn--primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

/* 轮廓按钮 */
.login-btn--outline {
  width: 100%;
  border: 2px solid #2563eb;
  background: transparent;
  color: #2563eb;
}

.login-btn--outline:hover {
  background: #f9fafb;
}

.login-btn--outline:disabled {
  opacity: 0.4;
  cursor: not-allowed;
  transform: none;
}

/* ===== 分割线 ===== */
.login-divider {
  display: flex;
  align-items: center;
  gap: 16px;
}

.login-divider__line {
  flex: 1;
  height: 1px;
  background: #e5e7eb;
}

.login-divider__text {
  font-size: 12px;
  color: #9ca3af;
  font-weight: 500;
  white-space: nowrap;
}

/* ===== 页脚 ===== */
.login-footer {
  margin-top: 32px;
  text-align: center;
  font-size: 12px;
  color: #9ca3af;
}
</style>
