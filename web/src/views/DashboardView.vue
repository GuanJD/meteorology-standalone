<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-title">服务概览</div>
        <div class="page-subtitle">天气预测、气象分析与数据下载运行状态</div>
      </div>
      <el-button :icon="Refresh" :loading="loading" @click="load">刷新</el-button>
    </div>

    <div class="stat-grid">
      <div class="card stat-card">
        <div class="stat-value">{{ summary.analysis?.total || 0 }}</div>
        <div class="stat-label">分析策略总数</div>
        <div class="stat-foot">
          <span>启用 {{ summary.analysis?.enabled || 0 }}</span>
          <span class="running">执行中 {{ summary.analysis?.running || 0 }}</span>
        </div>
      </div>
      <div class="card stat-card">
        <div class="stat-value">{{ summary.download?.total || 0 }}</div>
        <div class="stat-label">下载策略总数</div>
        <div class="stat-foot">
          <span>启用 {{ summary.download?.enabled || 0 }}</span>
          <span class="running">执行中 {{ summary.download?.running || 0 }}</span>
        </div>
      </div>
      <div class="card stat-card">
        <div class="stat-value">{{ summary.data?.threddsConfigured ? '已配置' : '未配置' }}</div>
        <div class="stat-label">THREDDS 服务</div>
        <div class="stat-foot mono">{{ summary.data?.threddsHost || '尚未设置服务地址' }}</div>
      </div>
      <div class="card stat-card">
        <div class="stat-value">{{ ncepExists ? '正常' : '缺失' }}</div>
        <div class="stat-label">NCEP 数据目录</div>
        <div class="stat-foot mono">{{ summary.data?.ncepPath }}</div>
      </div>
    </div>

    <el-row :gutter="18">
      <el-col :xs="24" :lg="12">
        <div class="card panel">
          <div class="panel-head">
            <span class="section-title">最近分析记录</span>
            <el-button link type="primary" @click="$router.push('/analysis-records')">查看全部</el-button>
          </div>
          <el-table :data="summary.recentAnalysisRecords || []" size="small" empty-text="暂无分析记录">
            <el-table-column prop="strategyName" label="策略" min-width="140" show-overflow-tooltip />
            <el-table-column prop="modelType" label="模型" width="110" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="analysisStatus(row.executeStatus).type" size="small">{{ analysisStatus(row.executeStatus).text }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="170" />
          </el-table>
        </div>
      </el-col>
      <el-col :xs="24" :lg="12">
        <div class="card panel">
          <div class="panel-head">
            <span class="section-title">最近下载记录</span>
            <el-button link type="primary" @click="$router.push('/download-records')">查看全部</el-button>
          </div>
          <el-table :data="summary.recentDownloadRecords || []" size="small" empty-text="暂无下载记录">
            <el-table-column prop="strategyName" label="策略" min-width="140" show-overflow-tooltip />
            <el-table-column prop="modelType" label="模型" width="110" />
            <el-table-column label="进度" width="100">
              <template #default="{ row }">{{ row.downloadedFiles || 0 }}/{{ row.totalFiles || 0 }}</template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="downloadStatus(row.executeStatus).type" size="small">{{ downloadStatus(row.executeStatus).text }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>

    <div class="card panel" style="margin-top: 18px">
      <div class="panel-head">
        <span class="section-title">数据目录</span>
        <el-button link type="primary" @click="$router.push('/config')">修改配置</el-button>
      </div>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="数据根目录"><span class="mono">{{ summary.config?.profile }}</span></el-descriptions-item>
        <el-descriptions-item label="THREDDS 地址"><span class="mono">{{ summary.config?.threddsHost || '未配置' }}</span></el-descriptions-item>
        <el-descriptions-item label="NCEP 目录"><span class="mono">{{ summary.config?.ncepPath }}</span></el-descriptions-item>
        <el-descriptions-item label="ECMWF 目录"><span class="mono">{{ summary.config?.ecmwfPath }}</span></el-descriptions-item>
        <el-descriptions-item label="报告目录"><span class="mono">{{ summary.config?.uploadPath }}</span></el-descriptions-item>
        <el-descriptions-item label="自动创建目录">{{ summary.config?.autoCreateDirectory ? '是' : '否' }}</el-descriptions-item>
      </el-descriptions>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { dashboardApi } from '../api'

const summary = ref({})
const loading = ref(false)
const ncepExists = computed(() => summary.value.data?.ncepExists)

async function load() {
  loading.value = true
  try {
    summary.value = await dashboardApi.summary()
  } finally {
    loading.value = false
  }
}

function analysisStatus(status) {
  const map = {
    0: { text: '待执行', type: 'info' },
    1: { text: '执行中', type: 'warning' },
    2: { text: '暂无数据', type: 'info' },
    3: { text: '有数据', type: 'success' },
    4: { text: '失败', type: 'danger' }
  }
  return map[status] || { text: status || '-', type: 'info' }
}

function downloadStatus(status) {
  const map = {
    0: { text: '成功', type: 'success' },
    1: { text: '失败', type: 'danger' },
    2: { text: '待执行', type: 'info' },
    3: { text: '执行中', type: 'warning' }
  }
  return map[status] || { text: status || '-', type: 'info' }
}

onMounted(load)
</script>

<style scoped>
.stat-card {
  padding: 18px 20px;
}

.stat-foot {
  margin-top: 14px;
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--muted);
}

.running {
  color: #e68a00;
}

.panel {
  padding: 18px 20px;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
</style>
