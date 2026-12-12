<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-title">天气预测</div>
        <div class="page-subtitle">基于本地 NCEP GFS / GFS-WAVE 数据与 THREDDS 服务</div>
      </div>
    </div>

    <el-card class="card" shadow="never">
      <el-form :model="form" label-width="90px" class="weather-form">
        <el-row :gutter="16">
          <el-col :xs="24" :md="8">
            <el-form-item label="数据源">
              <el-select v-model="form.dataSource" style="width: 100%">
                <el-option label="GFS 大气" value="GFS" />
                <el-option label="GFS-WAVE 海浪" value="GFS-WAVE" />
                <el-option label="ECMWF AIFS" value="ECMWF" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="纬度">
              <el-input-number v-model="form.latitude" :precision="4" :step="0.25" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="经度">
              <el-input-number v-model="form.longitude" :precision="4" :step="0.25" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="日期">
              <el-date-picker v-model="form.date" type="date" value-format="YYYY-MM-DD" placeholder="默认今天" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="气压层(Pa)">
              <el-input-number v-model="form.height" :step="1000" :min="1000" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="自定义变量">
              <el-input v-model="form.var" placeholder="逗号分隔，留空使用默认" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item>
          <el-button type="primary" :loading="loading.forecast" @click="forecast">未来 5 天预测</el-button>
          <el-button :loading="loading.current" @click="current">当前时刻预测</el-button>
          <el-button :loading="loading.nc" @click="buildNcFile">生成区域数据地址</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-if="forecastList.length" class="card result-card" shadow="never">
      <div class="section-title">未来 5 天预测</div>
      <div class="forecast-grid">
        <div v-for="(item, index) in forecastList" :key="index" class="forecast-item">
          <div class="forecast-time">{{ item.date }} {{ item.week }} {{ item.hour }}:00</div>
          <div class="forecast-weather">{{ item.weather }}</div>
          <div class="forecast-meta">
            <div v-if="form.dataSource === 'GFS-WAVE'">浪高：{{ item.wave }}</div>
            <div v-if="form.dataSource === 'GFS-WAVE'">涌浪：{{ item.swell }}</div>
            <div v-if="form.dataSource === 'GFS-WAVE'">周期：{{ item.cycle }}</div>
            <div v-if="form.dataSource !== 'GFS-WAVE'">温度：{{ item.temperature }}</div>
            <div v-if="form.dataSource !== 'GFS-WAVE'">降水：{{ item.rain }}</div>
            <div v-if="form.dataSource !== 'GFS-WAVE'">湿度：{{ item.humidity }}</div>
            <div v-if="form.dataSource !== 'GFS-WAVE'">能见度：{{ item.visibility }}</div>
            <div>风速：{{ item.wind }} m/s</div>
            <div>风向：{{ item.windDirection }}</div>
          </div>
        </div>
      </div>
    </el-card>

    <el-card v-if="currentResult" class="card result-card" shadow="never">
      <div class="section-title">当前时刻预测 · {{ currentResult.date }} {{ currentResult.hour }}:00</div>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="天气">{{ currentResult.weather }}</el-descriptions-item>
        <el-descriptions-item label="温度">{{ currentResult.temperature }}</el-descriptions-item>
        <el-descriptions-item label="降水">{{ currentResult.rain }}</el-descriptions-item>
        <el-descriptions-item label="风速">{{ currentResult.wind }} m/s</el-descriptions-item>
        <el-descriptions-item label="风向">{{ currentResult.windDirection }}</el-descriptions-item>
        <el-descriptions-item label="湿度">{{ currentResult.humidity }}</el-descriptions-item>
        <el-descriptions-item label="能见度">{{ currentResult.visibility }}</el-descriptions-item>
        <el-descriptions-item label="阵风等级">{{ currentResult.gust }}</el-descriptions-item>
        <el-descriptions-item label="降雪">{{ currentResult.snow }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card v-if="ncFileUrl" class="card result-card" shadow="never">
      <div class="section-title">区域气象数据下载地址</div>
      <el-input v-model="ncFileUrl" type="textarea" :rows="3" readonly />
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { weatherApi } from '../api'

const form = reactive({
  dataSource: 'GFS',
  latitude: 39.9042,
  longitude: 116.4074,
  date: null,
  height: 100000,
  var: ''
})

const loading = reactive({ forecast: false, current: false, nc: false })
const forecastList = ref([])
const currentResult = ref(null)
const ncFileUrl = ref('')

const toPayload = () => ({
  ...form,
  date: form.date ? new Date(`${form.date}T00:00:00+08:00`).getTime() : Date.now(),
  modelType: form.dataSource === 'GFS-WAVE' ? 'wave' : 'atmos',
  startLat: '20',
  endLat: '50',
  startLon: '100',
  endLon: '140'
})

const forecast = async () => {
  loading.forecast = true
  try {
    forecastList.value = await weatherApi.forecast(toPayload())
    if (!forecastList.value?.length) {
      ElMessage.warning('没有查询到预测数据，请确认本地数据文件是否存在')
    }
  } finally {
    loading.forecast = false
  }
}

const current = async () => {
  loading.current = true
  try {
    currentResult.value = await weatherApi.current(toPayload())
    if (!currentResult.value) {
      ElMessage.warning('当前时刻没有可用数据')
    }
  } finally {
    loading.current = false
  }
}

const buildNcFile = async () => {
  loading.nc = true
  try {
    ncFileUrl.value = await weatherApi.ncFile(toPayload())
    if (!ncFileUrl.value) {
      ElMessage.warning('未能生成地址，请检查数据源与 THREDDS 配置')
    }
  } finally {
    loading.nc = false
  }
}
</script>

<style scoped>
.weather-form {
  padding-top: 6px;
}

.result-card {
  margin-top: 18px;
}
</style>
