/**
 * @fileoverview 认证相关 API
 *
 * 职责：封装所有与用户认证（登录、注册、登出等）相关的 HTTP 请求方法。
 * 当前仅包含登录接口，后续可扩展注册、修改密码、刷新 token 等功能。
 *
 * 所有方法返回的都是 Promise，由调用方决定使用 async/await 还是 .then()。
 */

import api from './index'

/**
 * 认证 API 模块
 * 通过对象字面量将相关接口聚合在一起，便于调用方按命名空间使用，
 * 例如：authApi.login(username, password)
 */
export const authApi = {
  /**
   * 用户登录
   *
   * 向后端发送用户名和密码进行身份验证。如果验证成功，
   * 后端会返回一个 JWT token，由调用方负责将 token 存储到 localStorage。
   *
   * @param username - 登录用户名
   * @param password - 登录密码（明文传输，需依赖 HTTPS 保障安全）
   * @returns Promise，成功时返回后端响应中的 data 字段（通常包含 token 和用户信息）
   *          由于 api 实例的响应拦截器已经解包了 data 层，所以这里直接拿到业务数据
   *
   * 请求路径：POST /api/v1/auth/login
   * 请求体：JSON 格式 { username, password }
   */
  login(username: string, password: string) {
    return api.post('/auth/login', { username, password })
  }
}
