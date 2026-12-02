// ============================================================================
// 文件：chatweb-web/src/api/request.js
// 作用：axios 封装，统一处理请求头、响应拦截、错误提示。
// ----------------------------------------------------------------------------
// 技术栈说明（通俗版）：
//   axios 是前端最常用的 HTTP 请求库，用来向后端发接口请求。
//
//   baseURL='/api'：所有请求自动拼上 /api 前缀，配合 Vite 代理转发到后端 8080。
//
//   请求拦截器：发请求前自动往请求头塞 token（Authorization: Bearer xxx）。
//      token 在登录时存进了 localStorage，这里取出来带上，后端才能识别"你是谁"。
//
//   响应拦截器：后端返回的 JSON 是 { code, msg, data }。
//     - code===0 表示成功，直接返回 data（业务数据）；
//     - code===4001 表示未登录/token 失效，清除 token 并跳回登录页；
//     - 其它错误弹出 msg 提示，并 reject 出去让调用方捕获。
//
//   这样各个 api 函数就只关心业务数据，不用重复写错误处理。
// ============================================================================
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器：统一加 token
request.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('token')
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

// 响应拦截器：统一处理返回体
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 0) {
      return res.data          // 成功：把业务数据直接返回给调用方
    }
    if (res.code === 4001) {
      // 未登录/token 失效：清 token 回登录页
      sessionStorage.removeItem('token')
      router.push('/login')
      ElMessage.error('请先登录')
      return Promise.reject(res)
    }
    ElMessage.error(res.msg || '请求失败')
    return Promise.reject(res)
  },
  (error) => {
    ElMessage.error('网络异常，请稍后重试')
    return Promise.reject(error)
  }
)

export default request
