<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-title">下载记录</div>
        <div class="page-subtitle">查看下载任务执行结果与实时进度</div>
      </div>
    </div>

    <el-card class="card" shadow="never">
      <div class="toolbar">
        <el-input v-model="query.strategyId" placeholder="策略 ID（可选）" clearable style="width: 170px" @keyup.enter="load" />
        <el-button type="primary" @click="load">查询</el-button>
        <div class="spacer"></div>
        <el-button :icon="Refresh" circle @click="load" />
      </div>

      <el-table :data="page.list" v-loading="loading" empty-text="暂无下载记录">
        <el-table-column prop="id" label="记录 ID" width="90" />
        <el-table-column prop="strategyId" label="策略 ID" width="90" />
        <el-table-column prop="strategyName" label="任务名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="modelType" label="模型" width="120" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusOf(row.executeStatus).type" size="small">{{ statusOf(row.executeStatus).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="进度" width="180">
          <template #default="{ row }">
            <el-progress :percentage="percent(row)" :status="progressStatus(row.executeStatus)" :stroke-width="10" />
            <span class="muted">{{ row.downloadedFiles || 0 }} / {{ row.totalFiles || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="saveDir" label="保存目录" min-width="200" show-overflow-tooltip />
        <el-table-column prop="startTime" label="开始时间" width="170" />
        <el-table-column prop="endTime" label="结束时间" width="170" />
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openProgress(row)">查看进度</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 14px; display: flex; justify-content: flex-end">
        <el-pagination
          background
          layout="total, prev, pager, next, sizes"
          :total="page.total"
          :page-size="query.size"
          :current-page="query.page"
          :page-sizes="[10, 20, 50]"
          @current-change="(current) => { query.page = current; load() }"
          @size-change="(size) => { query.size = size; query.page = 1; load() }"
        />
      </div>
    </el-card>

    <el-dialog v-model="progressVisible" title="下载进度" width="520px" @closed="stopPolling">
      <div v-if="progress">
        <div class="progress-head">
          <el-tag :type="statusOf(progress.status).type">{{ statusOf(progress.status).text }}</el-tag>
          <span class="muted">{{ progress.downloaded || 0 }} / {{ progress.total || 0 }} 个文件</span>
        </div>
        <el-progress :percentage="percent(progress)" :status="progressStatus(progress.status)" :stroke-width="14" />
        <p class="muted" style="margin-top: 14px">{{ progress.message || '正在下载...' }}</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { downloadApi } from '../api'

const query = reactive({ strategyId: '', page: 1, size: 10 })
const page = reactive({ list: [], total: 0 })
const loading = ref(false)
const progressVisible = ref(false)
const progress = ref(null)
let timer = null
let currentId = null

const statusOf = (status) => {
  const map = {
    0: { text: '成功', type: 'success' },
    1: { text: '失败', type: 'danger' },
    2: { text: '待执行', type: 'info' },
    3: { text: '执行中', type: 'warning' }
  }
  return map[status] || { text: status || '-', type: 'info' }
}

const percent = (row) => {
  const total = Number(row?.total || row?.totalFiles || 0)
  const downloaded = Number(row?.downloaded || row?.downloadedFiles || 0)
  if (!total) {
    return row?.status === '0' || row?.executeStatus === '0' ? 100 : 0
  }
  return Math.min(100, Math.round((downloaded / total) * 100))
}

const progressStatus = (status) => {
  if (status === '0') return 'success'
  if (status === '1') return 'exception'
  return undefined
}

const load = async () => {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.strategyId) {
      params.strategyId = query.strategyId
    }
    const result = await downloadApi.records(params)
    page.list = result.list || []
    page.total = result.total || 0
  } finally {
    loading.value = false
  }
}

const startPolling = (id) => {
  stopPolling()
  currentId = id
  timer = setInterval(async () => {
    if (!currentId) return
    progress.value = await downloadApi.progress(currentId)
    if (progress.value?.status === '0' || progress.value?.status === '1') {
      load()
    }
  }, 2000)
}

const stopPolling = () => {
  currentId = null
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

const openProgress = async (row) => {
  progress.value = await downloadApi.progress(row.id)
  progressVisible.value = true
  if (row.executeStatus === '3') {
    startPolling(row.id)
  }
}

onMounted(load)
</script>

<style scoped>
.progress-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
</style>
