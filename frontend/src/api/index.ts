/**
 * @fileoverview Axios 实例与拦截器配置
 *
 * 职责：
 * 1. 创建一个全局唯一的 Axios 实例，所有 API 请求共用此实例
 * 2. 请求拦截器：自动从 localStorage 读取 token 并附加到请求头，实现无感认证
 * 3. 响应拦截器：统一处理响应数据格式、错误提示、401 未授权跳转
 *
 * 核心设计思路：
 * - 统一 baseURL（/api/v1），后续各模块只需写相对路径
 * - 30 秒超时，防止请求长时间挂起
 * - 响应拦截器的成功分支会从 { code, data, message } 结构中解包出 data，
 *   使得各组件调用 API 时直接拿到业务数据，无需关心外层包裹
 * - 响应拦截器的失败分支会拦截 401 状态码，自动清除过期 token 并跳转登录页
 */

import axios from 'axios'
import type { AxiosInstance, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

/**
 * 全局 Axios 实例
 * - baseURL: 所有请求路径的相对前缀，最终请求会发到 /api/v1/xxx
 * - timeout: 超时时间 30 秒（30000 毫秒），超时后自动 reject，进入响应拦截器的错误分支
 * - headers: 默认 Content-Type 为 application/json，文件上传时个别接口会覆盖此值
 */
const api: AxiosInstance = axios.create({
  baseURL: '/api/v1',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' }
})

/**
 * ========================
 * 请求拦截器
 * ========================
 *
 * 触发时机：每次发起 HTTP 请求之前
 * 核心逻辑：
 * 1. 从浏览器的 localStorage 中读取 key 为 'token' 的认证令牌
 * 2. 如果 token 存在，则在请求头的 Authorization 字段中附加 Bearer token
 *    格式: "Bearer <token>"
 * 3. 必须返回 config 对象，否则请求会被拦截器阻断
 *
 * 即使用户没有 token（未登录/登录过期），拦截器也不会报错，只是不带 Authorization 头，
 * 后端会根据接口是否需要认证来决定返回 401 还是公开数据
 */
api.interceptors.request.use(config => {
  // 从 localStorage 获取登录时保存的 token
  const token = localStorage.getItem('token')
  // 如果 token 存在，注入 Authorization 头，格式为 Bearer Token
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  // 必须返回 config，否则请求将被拦截
  return config
})

/**
 * ========================
 * 响应拦截器
 * ========================
 *
 * 接收两个回调函数：
 * 第一个：处理 HTTP 状态码为 2xx 的成功响应
 * 第二个：处理网络错误或非 2xx 的失败响应
 */
api.interceptors.response.use(
  /**
   * 成功响应处理（HTTP 状态码 2xx）
   *
   * @param response - Axios 响应对象，包含 config、data、headers、status 等字段
   * @returns 解包后的业务数据 data，或 blob 原始数据
   *
   * 核心逻辑：
   * 1. 如果响应类型是 blob（文件下载场景），直接返回原始 data 不做解包
   *    —— 因为 blob 响应没有 code/data/message 结构
   * 2. 从响应体中解构出 code、data、message 三个字段（后端统一返回格式）
   * 3. 如果 code === 200，表示业务处理成功，返回 data 给调用方
   *    调用方拿到的就是纯粹的业务数据，不需要再访问 .data.data
   * 4. 如果 code !== 200，弹出错误提示，返回一个 rejected Promise
   *    这样调用方的 catch 或 try/catch 可以捕获到错误
   */
  (response: AxiosResponse) => {
    // blob 类型响应通常用于文件下载，直接返回原始数据
    if (response.config.responseType === 'blob') {
      return response.data
    }
    // 解构后端统一响应格式：{ code, data, message }
    const { code, data, message } = response.data
    // code === 200 表示业务逻辑处理成功
    if (code === 200) {
      // 只返回业务数据，让调用方直接拿到有效载荷
      return data
    }
    // 业务逻辑失败：弹出错误消息，返回 rejected Promise
    ElMessage.error(message || '请求失败')
    return Promise.reject(new Error(message))
  },
  /**
   * 失败响应处理（HTTP 状态码非 2xx，或网络异常）
   *
   * @param error - Axios 错误对象，包含 response、message 等字段
   * @returns rejected Promise，将错误继续向下传递
   *
   * 核心逻辑：
   * 1. 判断 error.response.status 是否为 401（Unauthorized）
   *    —— 可能是 token 过期、无效、或被篡改
   * 2. 如果是 401，执行登出操作：
   *    a. 清除 localStorage 中的 token
   *    b. 使用 vue-router 跳转到 /login 登录页
   *    c. router.push 是异步操作，不会阻塞后续代码
   *    注意：这里没有阻止页面继续渲染，后续的错误提示仍会弹出
   * 3. 弹出错误提示，内容优先取 error.message，否则取 '网络错误'
   * 4. 返回 rejected Promise，让调用方可以统一处理异常
   */
  error => {
    // 处理 401 未授权：token 过期或无效，清除登录态并跳转至登录页
    if (error.response?.status === 401) {
      // 清除本地存储的 token，防止后续请求继续使用无效 token
      localStorage.removeItem('token')
      // 跳转到登录页
      router.push('/login')
    }
    // 弹出错误提示，优先使用服务器返回的错误消息，其次使用网络错误兜底
    ElMessage.error(error.message || '网络错误')
    // 返回 rejected Promise，让调用方也能捕获到此错误
    return Promise.reject(error)
  }
)

export default api
