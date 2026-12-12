<template>
  <el-container class="layout">
    <el-aside width="232px" class="sidebar">
      <div class="brand">
        <div class="brand-icon">气</div>
        <div>
          <div class="brand-title">独立气象服务</div>
          <div class="brand-sub">Meteorology Standalone</div>
        </div>
      </div>
      <el-menu :default-active="activeMenu" router class="menu" background-color="transparent" text-color="#c6d4eb" active-text-color="#ffffff">
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <span>服务概览</span>
        </el-menu-item>
        <el-menu-item index="/weather">
          <el-icon><Sunny /></el-icon>
          <span>天气预测</span>
        </el-menu-item>
        <el-sub-menu index="analysis">
          <template #title>
            <el-icon><DataAnalysis /></el-icon>
            <span>气象分析</span>
          </template>
          <el-menu-item index="/analysis">分析策略</el-menu-item>
          <el-menu-item index="/analysis-records">分析记录</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="download">
          <template #title>
            <el-icon><Download /></el-icon>
            <span>数据下载</span>
          </template>
          <el-menu-item index="/download">下载策略</el-menu-item>
          <el-menu-item index="/download-records">下载记录</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/config">
          <el-icon><Setting /></el-icon>
          <span>系统配置</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div>
          <span class="header-title">{{ currentTitle }}</span>
          <span class="header-divider">/</span>
          <span class="header-sub">天气预测 · 气象分析 · NCEP/ECMWF 数据下载</span>
        </div>
        <div class="header-right">
          <el-tag size="small" type="success" effect="dark">运行中</el-tag>
          <a class="h2-link" href="/h2-console" target="_blank">H2 控制台</a>
        </div>
      </el-header>
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <component :is="Component" />
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '服务概览')
</script>

<style scoped>
.layout {
  height: 100%;
}

.sidebar {
  background: linear-gradient(180deg, #0f1f3d 0%, #13294f 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 22px 20px 18px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.brand-icon {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  background: linear-gradient(135deg, #4f9bff, #2f7cf6);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 18px;
}

.brand-title {
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.brand-sub {
  font-size: 10px;
  color: #8ea6c8;
  margin-top: 2px;
}

.menu {
  border-right: none;
  padding: 10px 8px;
  flex: 1;
}

.menu :deep(.el-menu-item),
.menu :deep(.el-sub-menu__title) {
  border-radius: 8px;
  margin-bottom: 4px;
}

.menu :deep(.el-menu-item.is-active) {
  background: #1b3766 !important;
}

.menu :deep(.el-menu-item:hover),
.menu :deep(.el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.06) !important;
}

.header {
  background: #fff;
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 62px;
}

.header-title {
  font-weight: 600;
  font-size: 15px;
}

.header-divider {
  margin: 0 10px;
  color: #c4ccd8;
}

.header-sub {
  color: var(--muted);
  font-size: 12px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.h2-link {
  color: #2f7cf6;
  font-size: 12px;
  text-decoration: none;
}

.main {
  padding: 0;
  overflow: auto;
  background: var(--bg);
}
</style>
