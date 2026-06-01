import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'
import LoginPage from '../LoginPage.vue'

// Mock auth store
vi.mock('../../stores/auth', () => ({
  useAuthStore: vi.fn(() => ({
    login: vi.fn()
  }))
}))

function createWrapper() {
  const pinia = createPinia()
  setActivePinia(pinia)
  const router = createRouter({
    history: createWebHistory(),
    routes: [
      { path: '/', component: { template: '<div>home</div>' } },
      { path: '/login', component: LoginPage }
    ]
  })
  return mount(LoginPage, {
    global: {
      plugins: [pinia, router]
    }
  })
}

describe('LoginPage - 业务逻辑', () => {
  it('空用户名点击登录显示错误提示', async () => {
    const wrapper = createWrapper()
    // 点击登录按钮
    await wrapper.find('.login-btn').trigger('click')
    // 应该显示 "请输入用户名"
    expect(wrapper.find('.error-msg').exists()).toBe(true)
    expect(wrapper.find('.error-msg').text()).toBe('请输入用户名')
  })

  it('空密码点击登录显示错误提示', async () => {
    const wrapper = createWrapper()
    // 填入用户名
    const usernameInput = wrapper.find('input[type="text"]')
    await usernameInput.setValue('testuser')
    // 点击登录按钮
    await wrapper.find('.login-btn').trigger('click')
    // 应该显示 "请输入密码"
    expect(wrapper.find('.error-msg').exists()).toBe(true)
    expect(wrapper.find('.error-msg').text()).toBe('请输入密码')
  })
})

describe('LoginPage - 新 UI 视觉结构', () => {
  it('渲染渐变装饰头部区域', () => {
    const wrapper = createWrapper()
    expect(wrapper.find('.header-section').exists()).toBe(true)
  })

  it('渲染三个装饰光斑', () => {
    const wrapper = createWrapper()
    expect(wrapper.find('.deco-1').exists()).toBe(true)
    expect(wrapper.find('.deco-2').exists()).toBe(true)
    expect(wrapper.find('.deco-3').exists()).toBe(true)
  })

  it('渲染毛玻璃 Logo 图标', () => {
    const wrapper = createWrapper()
    expect(wrapper.find('.logo-icon').exists()).toBe(true)
    expect(wrapper.find('.logo-icon').text()).toBe('🏪')
  })

  it('渲染中英文标题和分隔线', () => {
    const wrapper = createWrapper()
    expect(wrapper.find('.main-title').text()).toBe('商户管理平台')
    expect(wrapper.find('.sub-title').text()).toBe('FRANCHISE MANAGEMENT')
    expect(wrapper.find('.divider').exists()).toBe(true)
  })

  it('渲染表单卡片和输入框', () => {
    const wrapper = createWrapper()
    expect(wrapper.find('.form-card').exists()).toBe(true)
    const inputWrappers = wrapper.findAll('.input-wrapper')
    expect(inputWrappers.length).toBe(2)
    const nativeInputs = wrapper.findAll('.native-input')
    expect(nativeInputs.length).toBe(2)
  })

  it('输入框包含 emoji 图标', () => {
    const wrapper = createWrapper()
    const icons = wrapper.findAll('.input-icon')
    expect(icons.length).toBe(2)
    expect(icons[0].text()).toBe('👤')
    expect(icons[1].text()).toBe('🔒')
  })

  it('渲染忘记密码链接', () => {
    const wrapper = createWrapper()
    expect(wrapper.find('.forgot-link').exists()).toBe(true)
    expect(wrapper.find('.forgot-link').text()).toBe('忘记密码？')
  })

  it('渲染注册引导文案', () => {
    const wrapper = createWrapper()
    expect(wrapper.find('.register-link').exists()).toBe(true)
    expect(wrapper.find('.register-link .link-text').text()).toBe('立即注册')
  })

  it('渲染登录按钮', () => {
    const wrapper = createWrapper()
    expect(wrapper.find('.login-btn').exists()).toBe(true)
  })

  it('渲染底部装饰点', () => {
    const wrapper = createWrapper()
    const dots = wrapper.findAll('.dot')
    expect(dots.length).toBe(3)
  })

  it('表单卡片区域有 form-section 容器', () => {
    const wrapper = createWrapper()
    expect(wrapper.find('.form-section').exists()).toBe(true)
  })

  it('底部装饰点容器存在', () => {
    const wrapper = createWrapper()
    expect(wrapper.find('.bottom-dots').exists()).toBe(true)
  })
})
