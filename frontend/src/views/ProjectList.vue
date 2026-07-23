<template>
  <div class="page-home">
    <div class="page-header">
      <div>
        <h2>项目列表</h2>
        <p class="page-desc">管理医疗方案评审项目，按项目组织病例和素材</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新建项目</el-button>
    </div>

    <!-- Stats cards -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="8">
        <div class="stat-card">
          <div class="stat-value">{{ totalProjects }}</div>
          <div class="stat-label">项目总数</div>
          <el-icon class="stat-icon" :size="36"><FolderOpened /></el-icon>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card">
          <div class="stat-value">{{ totalCases }}</div>
          <div class="stat-label">病例总数</div>
          <el-icon class="stat-icon" :size="36"><Document /></el-icon>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card">
          <div class="stat-value">{{ totalMaterials }}</div>
          <div class="stat-label">素材总数</div>
          <el-icon class="stat-icon" :size="36"><PictureFilled /></el-icon>
        </div>
      </el-col>
    </el-row>

    <!-- Search -->
    <div class="search-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索项目名称或描述..."
        clearable
        :prefix-icon="Search"
        style="width: 360px"
        @keyup.enter="fetchList"
        @clear="fetchList"
      />
    </div>

    <!-- Project grid -->
    <el-row :gutter="16" v-loading="loading">
      <el-col :span="8" v-for="p in projects" :key="p.id" style="margin-bottom: 16px">
        <el-card class="project-card" shadow="hover" @click="goDetail(p)">
          <div class="card-top">
            <span class="project-avatar">{{ p.name.charAt(0).toUpperCase() }}</span>
            <div class="card-meta">
              <div class="project-name">{{ p.name }}</div>
              <div class="project-date">{{ formatDate(p.createdAt) }}</div>
            </div>
            <el-tag :type="statusTag(p.status)" size="small">{{ statusText(p.status) }}</el-tag>
          </div>
          <div class="project-desc">{{ p.description || '暂无描述' }}</div>
          <div class="card-stats">
            <span><el-icon><Document /></el-icon> {{ p.caseCount || 0 }} 病例</span>
            <span class="card-actions" @click.stop>
              <el-button link type="primary" size="small" :icon="Edit" @click="openEdit(p)">编辑</el-button>
              <el-button link type="danger" size="small" :icon="Delete" @click="handleDelete(p)">删除</el-button>
            </span>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="!loading && projects.length === 0" description="暂无项目，点击右上角「新建项目」开始" />

    <el-pagination
      v-if="total > pageSize"
      class="pagination"
      v-model:current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      layout="total, prev, pager, next"
      @current-change="fetchList"
    />

    <!-- Create/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑项目' : '新建项目'" width="480px" :close-on-click-modal="false">
      <el-form :model="form" label-width="80px" @submit.prevent="handleSubmit">
        <el-form-item label="项目名称" required>
          <el-input v-model="form.name" placeholder="如：TAVR-2026-张某某" maxlength="200" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="描述该项目的背景和目的（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, FolderOpened, Document, PictureFilled, Edit, Delete } from '@element-plus/icons-vue'
import { getProjects, createProject, updateProject, deleteProject } from '@/api/projects'
import api from '@/api'

const router = useRouter()
const projects = ref<any[]>([])
const loading = ref(false)
const keyword = ref('')
const pageNum = ref(1)
const pageSize = ref(9)
const total = ref(0)

const totalProjects = ref(0)
const totalCases = ref(0)
const totalMaterials = ref(0)

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const submitting = ref(false)
const form = ref({ name: '', description: '' })

function statusTag(s: string) { return s === 'ACTIVE' ? 'success' : s === 'COMPLETED' ? 'info' : 'warning' }
function statusText(s: string) { return s === 'ACTIVE' ? '进行中' : s === 'COMPLETED' ? '已完成' : '已归档' }
function formatDate(d: string) { return d ? d.replace('T', ' ').substring(0, 10) : '' }

async function fetchList() {
  loading.value = true
  try {
    const res: any = await getProjects({ page: pageNum.value - 1, size: pageSize.value, keyword: keyword.value })
    projects.value = res.data.content || []
    total.value = res.data.totalElements || 0
    totalProjects.value = total.value
  } finally { loading.value = false }
}

async function fetchStats() {
  try {
    const res: any = await api.get('/stats')
    totalProjects.value = res.data.projects || 0
    totalCases.value = res.data.cases || 0
    totalMaterials.value = res.data.materials || 0
  } catch { /* ignore */ }
}

function openCreate() {
  editingId.value = null
  form.value = { name: '', description: '' }
  dialogVisible.value = true
}

function openEdit(row: any) {
  editingId.value = row.id
  form.value = { name: row.name, description: row.description || '' }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!form.value.name.trim()) { ElMessage.warning('请输入项目名称'); return }
  submitting.value = true
  try {
    editingId.value ? await updateProject(editingId.value, form.value) : await createProject(form.value)
    ElMessage.success(editingId.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    fetchList()
  } finally { submitting.value = false }
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(`确定删除项目"${row.name}"？将同时删除所有关联病例和素材。`, '确认删除', { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' })
    await deleteProject(row.id)
    ElMessage.success('删除成功')
    fetchList()
  } catch { /* cancelled */ }
}

function goDetail(row: any) { router.push(`/project/${row.id}`) }

onMounted(() => { fetchList(); fetchStats() })
</script>

<style scoped>
.page-home { padding: 24px 32px; max-width: 1200px; }
.page-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 24px; }
.page-header h2 { font-size: 22px; font-weight: 600; color: #1d2129; }
.page-desc { margin-top: 4px; font-size: 13px; color: #86909c; }
.stats-row { margin-bottom: 20px; }
.stat-card { background: #fff; border-radius: 10px; padding: 20px 24px; position: relative; overflow: hidden; box-shadow: 0 1px 4px rgba(0,0,0,0.04); }
.stat-value { font-size: 32px; font-weight: 700; color: #1d2129; }
.stat-label { font-size: 13px; color: #86909c; margin-top: 4px; }
.stat-icon { position: absolute; right: 16px; top: 50%; transform: translateY(-50%); color: #e5e6eb; }
.search-bar { margin-bottom: 16px; }
.project-card { cursor: pointer; border-radius: 10px; transition: all 0.2s; border: 1px solid #f0f0f0; }
.project-card:hover { transform: translateY(-2px); box-shadow: 0 4px 16px rgba(0,0,0,0.08); }
.card-top { display: flex; align-items: center; gap: 12px; }
.project-avatar { width: 40px; height: 40px; background: linear-gradient(135deg, #409eff, #337ecc); color: #fff; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-size: 18px; font-weight: 600; flex-shrink: 0; }
.card-meta { flex: 1; min-width: 0; }
.project-name { font-size: 15px; font-weight: 500; color: #1d2129; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.project-date { font-size: 12px; color: #86909c; margin-top: 2px; }
.project-desc { margin-top: 12px; font-size: 13px; color: #4e5969; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; min-height: 36px; }
.card-stats { margin-top: 12px; padding-top: 12px; border-top: 1px solid #f2f3f5; display: flex; justify-content: space-between; align-items: center; font-size: 12px; color: #86909c; }
.card-actions { display: flex; gap: 4px; }
.pagination { margin-top: 20px; justify-content: center; }
</style>
