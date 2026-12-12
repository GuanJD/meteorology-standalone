import { createRouter, createWebHashHistory } from 'vue-router'
import MainLayout from '../layouts/MainLayout.vue'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/',
      component: MainLayout,
      redirect: '/dashboard',
      children: [
        { path: 'dashboard', name: 'dashboard', component: () => import('../views/DashboardView.vue'), meta: { title: '服务概览' } },
        { path: 'weather', name: 'weather', component: () => import('../views/WeatherView.vue'), meta: { title: '天气预测' } },
        { path: 'analysis', name: 'analysis', component: () => import('../views/AnalysisView.vue'), meta: { title: '分析策略' } },
        { path: 'analysis-records', name: 'analysis-records', component: () => import('../views/AnalysisRecordsView.vue'), meta: { title: '分析记录' } },
        { path: 'download', name: 'download', component: () => import('../views/DownloadView.vue'), meta: { title: '下载策略' } },
        { path: 'download-records', name: 'download-records', component: () => import('../views/DownloadRecordsView.vue'), meta: { title: '下载记录' } },
        { path: 'config', name: 'config', component: () => import('../views/ConfigView.vue'), meta: { title: '系统配置' } }
      ]
    }
  ]
})

router.afterEach((to) => {
  document.title = `${to.meta.title || '气象服务'} - 独立气象服务`
})

export default router
