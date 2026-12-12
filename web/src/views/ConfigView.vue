<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-title">系统配置</div>
        <div class="page-subtitle">配置气象数据目录与 THREDDS 服务地址，保存后立即生效</div>
      </div>
      <el-button type="primary" :loading="saving" @click="save">保存配置</el-button>
    </div>

    <el-card class="card" shadow="never">
      <el-form :model="form" label-width="140px" style="max-width: 760px">
        <el-form-item label="数据根目录">
          <el-input v-model="form.profile" placeholder="如 ./data/meteorology" />
          <div class="muted">NCEP/ECMWF 子目录默认位于该目录下</div>
        </el-form-item>
        <el-form-item label="NCEP 数据目录">
          <el-input v-model="form.ncepPath" placeholder="如 ./data/meteorology/ncep/" />
        </el-form-item>
        <el-form-item label="ECMWF 数据目录">
          <el-input v-model="form.ecmwfPath" placeholder="如 ./data/meteorology/ecmwf/" />
        </el-form-item>
        <el-form-item label="报告/上传目录">
          <el-input v-model="form.uploadPath" placeholder="如 ./data/upload/" />
        </el-form-item>
        <el-form-item label="THREDDS 地址">
          <el-input v-model="form.threddsHost" placeholder="如 https://thredds.example.com/thredds" />
          <div class="muted">用于生成区域气象数据 OPeNDAP 下载地址</div>
        </el-form-item>
        <el-form-item label="自动创建目录">
          <el-switch v-model="form.autoCreateDirectory" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">保存配置</el-button>
          <el-button @click="load">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="card" shadow="never" style="margin-top: 18px">
      <div class="section-title">当前生效配置</div>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="数据根目录">{{ current.profile }}</el-descriptions-item>
        <el-descriptions-item label="NCEP 目录">{{ current.ncepPath }}</el-descriptions-item>
        <el-descriptions-item label="ECMWF 目录">{{ current.ecmwfPath }}</el-descriptions-item>
        <el-descriptions-item label="上传目录">{{ current.uploadPath }}</el-descriptions-item>
        <el-descriptions-item label="THREDDS">{{ current.threddsHost || '未配置' }}</el-descriptions-item>
        <el-descriptions-item label="自动创建目录">{{ current.autoCreateDirectory ? '是' : '否' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="card" shadow="never" style="margin-top: 18px">
      <div class="section-title">服务入口</div>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="REST API">/api</el-descriptions-item>
        <el-descriptions-item label="H2 控制台">/h2-console（JDBC URL: jdbc:h2:file:./data/meteorology）</el-descriptions-item>
        <el-descriptions-item label="前端开发">cd web &amp;&amp; npm run dev（代理到 8080）</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { configApi } from '../api'

const saving = ref(false)
const form = reactive({
  profile: '',
  ncepPath: '',
  ecmwfPath: '',
  uploadPath: '',
  threddsHost: '',
  autoCreateDirectory: true
})
const current = reactive({})

const load = async () => {
  const data = await configApi.get()
  Object.assign(current, data)
  Object.assign(form, {
    profile: data.profile,
    ncepPath: data.ncepPath,
    ecmwfPath: data.ecmwfPath,
    uploadPath: data.uploadPath,
    threddsHost: data.threddsHost,
    autoCreateDirectory: data.autoCreateDirectory
  })
}

const save = async () => {
  saving.value = true
  try {
    const data = await configApi.update({
      'meteorology.profile': form.profile,
      'meteorology.ncep-path': form.ncepPath,
      'meteorology.ecmwf-path': form.ecmwfPath,
      'meteorology.upload-path': form.uploadPath,
      'meteorology.thredds-host': form.threddsHost,
      'meteorology.auto-create-directory': String(form.autoCreateDirectory)
    })
    Object.assign(current, data)
    ElMessage.success('配置已保存并生效')
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>
