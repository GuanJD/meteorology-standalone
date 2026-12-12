import axios from 'axios'
import { ElMessage } from 'element-plus'

const http = axios.create({
  baseURL: '/api',
  timeout: 120000
})

http.interceptors.response.use(
  (response) => {
    if (response.config.responseType === 'blob') {
      return response
    }
    const body = response.data
    if (body && typeof body === 'object' && 'code' in body) {
      if (body.code !== 0) {
        ElMessage.error(body.message || '请求失败')
        return Promise.reject(new Error(body.message || '请求失败'))
      }
      return body.data
    }
    return body
  },
  (error) => {
    const message = error?.response?.data?.message || error.message || '网络请求失败'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default http

export const weatherApi = {
  forecast: (data) => http.post('/weather/forecast', data),
  current: (data) => http.post('/weather/current', data),
  ncFile: (data) => http.post('/weather/ncfile', data),
  overview: () => http.get('/weather/overview'),
  windLevel: (speed) => http.get('/weather/calc/wind-level', { params: { speed } }),
  windDirection: (u, v) => http.get('/weather/calc/wind-direction', { params: { u, v } }),
  fogLevel: (visibility) => http.get('/weather/calc/fog-level', { params: { visibility } })
}

export const dashboardApi = {
  summary: () => http.get('/dashboard/summary')
}

export const analysisApi = {
  page: (params) => http.get('/analysis/strategies', { params }),
  get: (id) => http.get(`/analysis/strategies/${id}`),
  create: (data) => http.post('/analysis/strategies', data),
  update: (id, data) => http.put(`/analysis/strategies/${id}`, data),
  remove: (id) => http.delete(`/analysis/strategies/${id}`),
  toggle: (id, enabled) => http.put(`/analysis/strategies/${id}/status`, null, { params: { enabled } }),
  execute: (id) => http.post(`/analysis/strategies/${id}/execute`),
  records: (params) => http.get('/analysis/records', { params }),
  record: (id) => http.get(`/analysis/records/${id}`),
  download(id) {
    return window.open(`/api/analysis/records/${id}/download`, '_blank')
  }
}

export const downloadApi = {
  page: (params) => http.get('/download/strategies', { params }),
  get: (id) => http.get(`/download/strategies/${id}`),
  create: (data) => http.post('/download/strategies', data),
  update: (id, data) => http.put(`/download/strategies/${id}`, data),
  remove: (id) => http.delete(`/download/strategies/${id}`),
  toggle: (id, enabled) => http.put(`/download/strategies/${id}/status`, null, { params: { enabled } }),
  test: (id) => http.post(`/download/strategies/${id}/test-connect`),
  execute: (id) => http.post(`/download/strategies/${id}/execute`),
  records: (params) => http.get('/download/records', { params }),
  record: (id) => http.get(`/download/records/${id}`),
  progress: (id) => http.get(`/download/records/${id}/progress`),
  params: (type) => http.get('/download/params', { params: { type } }),
  importParameters: (file) => {
    const form = new FormData()
    form.append('file', file)
    return http.post('/download/import-parameters', form, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  cronPreview: (payload) => http.post('/download/cron/preview', payload),
  cronValidate: (expression) => http.get('/download/cron/validate', { params: { expression } })
}

export const configApi = {
  get: () => http.get('/config'),
  update: (data) => http.put('/config', data)
}

export const metaApi = {
  models: () => http.get('/meta/models'),
  conditions: () => http.get('/meta/conditions'),
  variables: (modelType) => http.get('/meta/variables', { params: { modelType } }),
  download: () => http.get('/meta/download'),
  cron: () => http.get('/meta/cron')
}
