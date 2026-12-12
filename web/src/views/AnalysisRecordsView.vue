<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-title">分析记录</div>
        <div class="page-subtitle">查看策略执行结果，下载生成的 Excel 分析报告</div>
      </div>
    </div>

    <el-card class="card" shadow="never">
      <div class="toolbar">
        <el-input v-model="query.strategyId" placeholder="策略 ID（可选）" clearable style="width: 170px" @keyup.enter="load" />
        <el-button type="primary" @click="load">查询</el-button>
        <div class="spacer"></div>
      </div>

      <el-table :data="page.list" v-loading="loading" empty-text="暂无分析记录">
        <el-table-column prop="id" label="记录 ID" width="90" />
        <el-table-column prop="strategyId" label="策略 ID" width="90" />
        <el-table-column prop="strategyName" label="策略名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="modelType" label="模型" width="110" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusOf(row.executeStatus).type" size="small">{{ statusOf(row.executeStatus).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="matchedCount" label="匹配坐标数" width="110" />
        <el-table-column prop="message" label="说明" min-width="200" show-overflow-tooltip />
        <el-table-column prop="startTime" label="开始时间" width="170" />
        <el-table-column prop="endTime" label="结束时间" width="170" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :disabled="!row.excelPath" @click="download(row)">下载报告</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          background
          layout="total, prev, pager, next, sizes"
          :total="page.total"
          :page-size="query.size"
          :current-page="query.page"
          :page-sizes="[10, 20, 50]"
          @current-change="onPageChange"
          @size-change="onSizeChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="分析记录详情" width="720px">
      <el-descriptions v-if="detail" :column="2" border>
        <el-descriptions-item label="记录 ID">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="策略 ID">{{ detail.strategyId }}</el-descriptions-item>
        <el-descriptions-item label="策略名称">{{ detail.strategyName }}</el-descriptions-item>
        <el-descriptions-item label="模型">{{ detail.modelType }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusOf(detail.executeStatus).text }}</el-descriptions-item>
        <el-descriptions-item label="匹配坐标数">{{ detail.matchedCount }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ detail.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ detail.endTime }}</el-descriptions-item>
        <el-descriptions-item label="报告文件" :span="2"><span class="mono">{{ detail.excelPath || '无' }}</span></el-descriptions-item>
        <el-descriptions-item label="说明" :span="2">{{ detail.message || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { analysisApi } from '../api'

const query = reactive({ strategyId: '', page: 1, size: 10 })
const page = reactive({ list: [], total: 0 })
const loading = ref(false)
const detailVisible = ref(false)
const detail = ref(null)
let refreshTimer = null

const statusOf = (status) => {
  const map = {
    0: { text: '待执行', type: 'info' },
    1: { text: '执行中', type: 'warning' },
    2: { text: '暂无数据', type: 'info' },
    3: { text: '有数据', type: 'success' },
    4: { text: '失败', type: 'danger' }
  }
  return map[status] || { text: status || '-', type: 'info' }
}

const load = async () => {
  loading.value = true
  try {
    const params = { page: query.page, size: query.size }
    if (query.strategyId) {
      params.strategyId = query.strategyId
    }
    const result = await analysisApi.records(params)
    page.list = result.list || []
    page.total = result.total || 0
  } finally {
    loading.value = false
  }
}

const download = (row) => {
  if (!row.excelPath) {
    ElMessage.warning('该记录尚未生成报告')
    return
  }
  window.open(`/api/analysis/records/${row.id}/download`, '_blank')
}

const onPageChange = (current) => {
  query.page = current
  load()
}

const onSizeChange = (size) => {
  query.size = size
  query.page = 1
  load()
}

const scheduleRefresh = () => {
  refreshTimer = setInterval(() => {
    if (page.list.some((item) => item.executeStatus === '1')) {
      load()
    }
  }, 5000)
}

onMounted(() => {
  load()
  scheduleRefresh()
})
</script>

<style scoped>
.pagination {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}
</style>
