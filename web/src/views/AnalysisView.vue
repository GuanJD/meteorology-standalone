<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-title">分析策略</div>
        <div class="page-subtitle">按区域、时间与过滤规则匹配气象数据并生成 Excel 报告</div>
      </div>
      <el-button type="primary" @click="openCreate">新建策略</el-button>
    </div>

    <el-card class="card" shadow="never">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="按策略名称搜索" clearable style="width: 220px" @keyup.enter="load" />
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
          <el-option label="启用" value="0" />
          <el-option label="关闭" value="1" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <div class="spacer"></div>
      </div>

      <el-table :data="page.list" v-loading="loading" empty-text="暂无分析策略">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="strategyName" label="策略名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="modelType" label="模型" width="120" />
        <el-table-column label="区域" min-width="180">
          <template #default="{ row }">
            <span v-if="row.subRegion" class="mono">
              {{ row.subRegion.bottomLat }}~{{ row.subRegion.topLat }} / {{ row.subRegion.leftLon }}~{{ row.subRegion.rightLon }}
            </span>
            <span v-else class="muted">全国</span>
          </template>
        </el-table-column>
        <el-table-column label="规则" width="80">
          <template #default="{ row }">{{ row.filterRuleList?.length || 0 }}</template>
        </el-table-column>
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
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :loading="executing === row.id" @click="execute(row)">执行</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑分析策略' : '新建分析策略'" width="860px" destroy-on-close>
      <el-form :model="form" label-width="96px">
        <el-row :gutter="16">
          <el-col :xs="24" :md="12">
            <el-form-item label="策略名称" required>
              <el-input v-model="form.strategyName" placeholder="请输入策略名称" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="气象模型" required>
              <el-select v-model="form.modelType" style="width: 100%" @change="onModelChange">
                <el-option v-for="model in models" :key="model.code" :label="model.showName || model.code" :value="model.code" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="模型名称">
              <el-input v-model="form.modelName" placeholder="可选，展示用名称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">分析区域</el-divider>
        <el-row :gutter="16">
          <el-col :span="6"><el-form-item label="北纬"><el-input v-model="form.subRegion.topLat" placeholder="如 50" /></el-form-item></el-col>
          <el-col :span="6"><el-form-item label="南纬"><el-input v-model="form.subRegion.bottomLat" placeholder="如 20" /></el-form-item></el-col>
          <el-col :span="6"><el-form-item label="西经"><el-input v-model="form.subRegion.leftLon" placeholder="如 100" /></el-form-item></el-col>
          <el-col :span="6"><el-form-item label="东经"><el-input v-model="form.subRegion.rightLon" placeholder="如 140" /></el-form-item></el-col>
        </el-row>

        <el-divider content-position="left">分析时间范围</el-divider>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="form.filterTime"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            style="width: 100%"
          />
          <div class="muted" style="margin-top: 4px">留空默认分析最近 5 天数据</div>
        </el-form-item>

        <el-divider content-position="left">过滤规则</el-divider>
        <div v-if="!form.filterRuleList.length" class="muted" style="margin-bottom: 8px">未配置过滤规则时，将统计区域内的全部变量。</div>
        <div v-for="(rule, index) in form.filterRuleList" :key="index" class="rule-row">
          <el-select v-model="rule.code" placeholder="变量" filterable style="width: 100%">
            <el-option v-for="variable in variables" :key="variable.name" :label="`${variable.name} - ${variable.cnDescription}`" :value="variable.name" />
          </el-select>
          <el-select v-model="rule.condition" placeholder="条件" style="width: 100%">
            <el-option v-for="condition in conditions" :key="condition.code" :label="condition.name" :value="condition.code" />
          </el-select>
          <el-input v-model="rule.value" placeholder="值" />
          <el-select v-if="index > 0" v-model="rule.related" placeholder="关系" style="width: 100%">
            <el-option label="并且" value="1" />
            <el-option label="或者" value="2" />
          </el-select>
          <el-input v-else model-value="-" disabled />
          <el-button circle type="danger" plain :icon="Delete" @click="form.filterRuleList.splice(index, 1)" />
        </div>
        <el-button plain :icon="Plus" @click="addRule">添加规则</el-button>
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
import { Delete, Plus } from '@element-plus/icons-vue'
import { analysisApi, metaApi } from '../api'

const query = reactive({ keyword: '', status: '', page: 1, size: 10 })
const page = reactive({ list: [], total: 0 })
const loading = ref(false)
const saving = ref(false)
const executing = ref(null)
const dialogVisible = ref(false)
const models = ref([])
const conditions = ref([])
const variables = ref([])

const emptyForm = () => ({
  id: null,
  strategyName: '',
  modelType: 'NCEP_GFS',
  modelName: '',
  status: '0',
  subRegion: { topLat: '', bottomLat: '', leftLon: '', rightLon: '' },
  filterRuleList: [],
  filterTime: []
})

const form = reactive(emptyForm())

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
    const result = await analysisApi.page({ ...query })
    page.list = result.list || []
    page.total = result.total || 0
  } finally {
    loading.value = false
  }
}

const loadMeta = async () => {
  const [modelList, conditionList] = await Promise.all([metaApi.models(), metaApi.conditions()])
  models.value = modelList || []
  conditions.value = conditionList || []
}

const loadVariables = async (modelType) => {
  if (!modelType) {
    variables.value = []
    return
  }
  variables.value = (await metaApi.variables(modelType)) || []
}

const onModelChange = (value) => loadVariables(value)

const addRule = () => {
  form.filterRuleList.push({ code: '', condition: '5', value: '', related: '1', index: form.filterRuleList.length })
}

const openCreate = () => {
  Object.assign(form, emptyForm())
  form.filterTime = []
  loadVariables(form.modelType)
  dialogVisible.value = true
}

const openEdit = async (row) => {
  const detail = await analysisApi.get(row.id)
  Object.assign(form, {
    ...emptyForm(),
    ...detail,
    subRegion: detail.subRegion || { topLat: '', bottomLat: '', leftLon: '', rightLon: '' },
    filterRuleList: detail.filterRuleList || [],
    filterTime: (detail.filterTime || []).map((item) => new Date(item))
  })
  loadVariables(form.modelType)
  dialogVisible.value = true
}

const save = async () => {
  if (!form.strategyName) {
    ElMessage.warning('请输入策略名称')
    return
  }
  saving.value = true
  try {
    const payload = {
      ...form,
      filterTime: (form.filterTime || []).map((item) => new Date(item).getTime()),
      filterRuleList: form.filterRuleList.map((rule, index) => ({ ...rule, index }))
    }
    if (form.id) {
      await analysisApi.update(form.id, payload)
    } else {
      await analysisApi.create(payload)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const execute = async (row) => {
  executing.value = row.id
  try {
    await analysisApi.execute(row.id)
    ElMessage.success('分析任务已提交执行')
    load()
  } finally {
    executing.value = null
  }
}

const toggle = async (row, enabled) => {
  await analysisApi.toggle(row.id, enabled)
  row.status = enabled ? '0' : '1'
  ElMessage.success(enabled ? '已启用' : '已停用')
}

const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除策略「${row.strategyName}」及其执行记录吗？`, '提示', { type: 'warning' })
  await analysisApi.remove(row.id)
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

onMounted(async () => {
  await loadMeta()
  load()
})
</script>

<style scoped>
.pagination {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}
</style>
