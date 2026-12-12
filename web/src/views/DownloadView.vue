<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-title">下载策略</div>
        <div class="page-subtitle">定时下载 NCEP GFS / GFS-WAVE / ECMWF AIFS 气象数据</div>
      </div>
      <el-button type="primary" @click="openCreate">新建策略</el-button>
    </div>

    <el-card class="card" shadow="never">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="按任务名称搜索" clearable style="width: 220px" @keyup.enter="load" />
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
          <el-option label="启用" value="0" />
          <el-option label="关闭" value="1" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <div class="spacer"></div>
      </div>

      <el-table :data="page.list" v-loading="loading" empty-text="暂无下载策略">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="taskName" label="任务名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="modelType" label="模型" width="120" />
        <el-table-column prop="downloadMethod" label="方式" width="100" />
        <el-table-column prop="cronExpression" label="Cron" width="150" show-overflow-tooltip />
        <el-table-column prop="nextExecTime" label="下次执行" width="170" />
        <el-table-column label="启用" width="80">
          <template #default="{ row }">
            <el-switch :model-value="row.status === '0'" @change="(value) => toggle(row, value)" />
          </template>
        </el-table-column>
        <el-table-column label="执行状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusOf(row.executeStatus).type" size="small">{{ statusOf(row.executeStatus).text }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="execute(row)">执行</el-button>
            <el-button link @click="testConnect(row)">测试</el-button>
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑下载策略' : '新建下载策略'" width="880px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-row :gutter="16">
          <el-col :xs="24" :md="12">
            <el-form-item label="任务名称" required>
              <el-input v-model="form.taskName" placeholder="请输入任务名称" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="气象模型" required>
              <el-select v-model="form.modelType" style="width: 100%">
                <el-option label="GFS 大气" value="NCEP_GFS" />
                <el-option label="GFS-WAVE 海浪" value="NCEP_WAVE" />
                <el-option label="ECMWF AIFS" value="ECMWF_AIFS" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="数据类型">
              <el-select v-model="form.dataType" style="width: 100%">
                <el-option label="系统数据" value="system" />
                <el-option label="自定义数据" value="custom" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="下载方式">
              <el-select v-model="form.downloadMethod" style="width: 100%">
                <el-option label="HTTPS 直连" value="https" />
                <el-option label="GRIB 过滤" value="grib" />
                <el-option label="OpenDAP" value="OpenDAP" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">下载参数</el-divider>
        <el-form-item label="过滤地址">
          <el-input v-model="form.downloadConfig.filterUrl" type="textarea" :rows="3" placeholder="可选，如 &var_TMP=on&lev_surface=on&subregion=&leftlon=100&rightlon=140&toplat=50&bottomlat=20" />
        </el-form-item>
        <el-form-item label="参数模板">
          <el-upload :auto-upload="false" :show-file-list="false" :on-change="importParameters" accept=".xlsx,.xls">
            <el-button plain>导入 Excel 参数模板</el-button>
          </el-upload>
          <span class="muted" style="margin-left: 10px">导入后自动填充过滤地址</span>
        </el-form-item>

        <el-divider content-position="left">调度配置</el-divider>
        <el-form-item label="任务类型">
          <el-radio-group v-model="cron.jobType">
            <el-radio :value="0">循环任务</el-radio>
            <el-radio :value="1">单次任务</el-radio>
            <el-radio :value="2">Cron 表达式</el-radio>
          </el-radio-group>
        </el-form-item>

        <template v-if="cron.jobType === 0">
          <el-form-item label="执行频率">
            <el-radio-group v-model="cron.execFrequency">
              <el-radio :value="0">每日</el-radio>
              <el-radio :value="1">每周</el-radio>
              <el-radio :value="2">每月</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item v-if="cron.execFrequency === 1" label="星期">
            <el-select v-model="cron.weeks" multiple style="width: 100%" placeholder="选择星期（1=周一 ... 7=周日）">
              <el-option v-for="day in 7" :key="day" :label="`星期${day}`" :value="day" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="cron.execFrequency === 2" label="月份">
            <el-select v-model="cron.months" multiple style="width: 100%" placeholder="选择月份">
              <el-option v-for="month in 12" :key="month" :label="`${month} 月`" :value="month" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="cron.execFrequency === 2" label="日期">
            <el-select v-model="cron.monthDay" multiple style="width: 100%" placeholder="留空表示每月最后一天">
              <el-option v-for="day in 31" :key="day" :label="`${day} 日`" :value="day" />
            </el-select>
          </el-form-item>
          <el-form-item label="运行规则">
            <el-radio-group v-model="cron.ruleType">
              <el-radio :value="0">指定时间</el-radio>
              <el-radio :value="1">重复执行</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item v-if="cron.ruleType === 0" label="指定时间">
            <el-time-picker v-model="cron.ruleTime" format="HH:mm" value-format="HH:mm" placeholder="选择时间" />
          </el-form-item>
          <template v-else>
            <el-form-item label="间隔数值">
              <el-input-number v-model="cron.ruleValue" :min="1" />
            </el-form-item>
            <el-form-item label="间隔单位">
              <el-select v-model="cron.ruleFuc" style="width: 160px">
                <el-option label="分钟" value="分钟" />
                <el-option label="小时" value="小时" />
              </el-select>
            </el-form-item>
          </template>
        </template>

        <el-form-item v-if="cron.jobType === 1" label="执行时间">
          <el-date-picker v-model="cron.date" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="选择执行时间" style="width: 100%" />
        </el-form-item>

        <el-form-item label="Cron 表达式">
          <el-input v-model="form.cronExpression" placeholder="六段 Quartz Cron，如 0 0 6 * * ?">
            <template #append>
              <el-button :loading="previewing" @click="previewCron">生成 / 预览</el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item v-if="cronPreview">
          <el-alert :type="cronPreview.valid ? 'success' : 'error'" :closable="false" show-icon>
            <template #title>
              {{ cronPreview.valid ? `表达式有效` : (cronPreview.message || '表达式无效') }}
            </template>
            <div v-if="cronPreview.nextTimes?.length" class="muted" style="margin-top: 4px">
              下次执行：{{ cronPreview.nextTimes.join('、') }}
            </div>
          </el-alert>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { downloadApi } from '../api'

const query = reactive({ keyword: '', status: '', page: 1, size: 10 })
const page = reactive({ list: [], total: 0 })
const loading = ref(false)
const saving = ref(false)
const previewing = ref(false)
const dialogVisible = ref(false)
const cronPreview = ref(null)

const emptyCron = () => ({
  jobType: 2,
  execFrequency: 0,
  ruleType: 0,
  ruleTime: '06:00',
  ruleValue: 6,
  ruleFuc: '小时',
  weeks: [],
  months: [],
  monthDay: [],
  date: ''
})

const emptyForm = () => ({
  id: null,
  taskName: '',
  modelType: 'NCEP_GFS',
  dataType: 'system',
  downloadMethod: 'https',
  status: '0',
  cronExpression: '',
  downloadConfig: {
    filterUrl: '',
    variables: [],
    levels: [],
    subregion: {}
  }
})

const form = reactive(emptyForm())
const cron = reactive(emptyCron())

const statusOf = (status) => {
  const map = {
    0: { text: '成功', type: 'success' },
    1: { text: '失败', type: 'danger' },
    2: { text: '待执行', type: 'info' },
    3: { text: '执行中', type: 'warning' }
  }
  return map[status] || { text: status || '-', type: 'info' }
}

const load = async () => {
  loading.value = true
  try {
    const result = await downloadApi.page({ ...query })
    page.list = result.list || []
    page.total = result.total || 0
  } finally {
    loading.value = false
  }
}

const openCreate = () => {
  Object.assign(form, emptyForm())
  Object.assign(cron, emptyCron())
  cronPreview.value = null
  dialogVisible.value = true
}

const openEdit = async (row) => {
  const detail = await downloadApi.get(row.id)
  Object.assign(form, emptyForm(), detail)
  form.downloadConfig = detail.downloadConfig || { filterUrl: '', variables: [], levels: [], subregion: {} }
  Object.assign(cron, emptyCron(), detail.cronInfo || {})
  cronPreview.value = null
  dialogVisible.value = true
}

const buildCronInfo = () => ({
  jobType: cron.jobType,
  execFrequency: cron.execFrequency,
  ruleType: cron.ruleType,
  ruleTime: cron.ruleTime,
  ruleValue: cron.ruleValue,
  ruleFuc: cron.ruleFuc,
  weeks: cron.weeks,
  months: cron.months,
  monthDay: cron.monthDay,
  date: cron.date
})

const previewCron = async () => {
  previewing.value = true
  try {
    const payload = cron.jobType === 2
      ? { expression: form.cronExpression }
      : { cronInfo: buildCronInfo() }
    const result = await downloadApi.cronPreview(payload)
    cronPreview.value = result
    if (result.cron) {
      form.cronExpression = result.cron
    }
  } finally {
    previewing.value = false
  }
}

const importParameters = async (uploadFile) => {
  if (!uploadFile?.raw) {
    return
  }
  const config = await downloadApi.importParameters(uploadFile.raw)
  form.downloadConfig = { ...form.downloadConfig, ...config }
  ElMessage.success('参数模板导入成功')
}

const save = async () => {
  if (!form.taskName) {
    ElMessage.warning('请输入任务名称')
    return
  }
  saving.value = true
  try {
    const payload = {
      ...form,
      cronInfo: buildCronInfo()
    }
    if (form.id) {
      await downloadApi.update(form.id, payload)
    } else {
      await downloadApi.create(payload)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const toggle = async (row, enabled) => {
  await downloadApi.toggle(row.id, enabled)
  row.status = enabled ? '0' : '1'
  ElMessage.success(enabled ? '已启用' : '已停用')
  load()
}

const execute = async (row) => {
  const recordId = await downloadApi.execute(row.id)
  ElMessage.success(`下载任务已提交，记录 ID: ${recordId}`)
  load()
}

const testConnect = async (row) => {
  const result = await downloadApi.test(row.id)
  if (result) {
    ElMessage.success('连接成功，下载地址可用')
  } else {
    ElMessage.warning('连接失败，可能是数据尚未发布或网络不可达')
  }
}

const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除下载策略「${row.taskName}」及其执行记录吗？`, '提示', { type: 'warning' })
  await downloadApi.remove(row.id)
  ElMessage.success('已删除')
  load()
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

onMounted(load)
</script>

<style scoped>
.pagination {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}
</style>
