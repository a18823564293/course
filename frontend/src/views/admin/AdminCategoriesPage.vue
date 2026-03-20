<template>
  <div class="page-stack">
    <section class="page-hero">
      <div>
        <p class="section-kicker">CATEGORY MANAGEMENT</p>
        <h2>先把分类理顺，前后台展示都会跟着清楚。</h2>
        <p>分类会同步影响课程资料、代理选品和学员市场页。</p>
      </div>
      <div class="page-hero-actions">
        <span class="status-pill">当前分类数 {{ categories.length }}</span>
      </div>
    </section>

    <section class="content-grid">
      <article class="glass-panel">
        <div class="section-head">
          <div>
            <p class="section-kicker">EDITOR</p>
            <h2>{{ form.id ? '编辑分类' : '新建分类' }}</h2>
          </div>
        </div>
        <el-form label-position="top">
          <el-form-item label="分类名称">
            <el-input v-model="form.name" placeholder="例如 AI 实战、增长运营" />
          </el-form-item>
          <el-form-item label="排序值">
            <el-input-number v-model="form.sortNo" :min="0" />
          </el-form-item>
          <div class="inline-actions">
            <el-button type="primary" @click="saveCategory">{{ form.id ? '保存分类' : '创建分类' }}</el-button>
            <el-button @click="resetForm">重置</el-button>
          </div>
        </el-form>
      </article>

      <article class="glass-panel page-table">
        <div class="toolbar-row">
          <div>
            <p class="section-kicker">LIST</p>
            <h2>分类列表</h2>
          </div>
          <el-button plain @click="loadCategories">刷新列表</el-button>
        </div>
        <el-table :data="categories" border>
          <el-table-column prop="id" label="ID" width="90" />
          <el-table-column prop="name" label="分类名称" min-width="180" />
          <el-table-column prop="sortNo" label="排序" width="100" />
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-space>
                <el-button size="small" @click="editCategory(row)">编辑</el-button>
                <el-button size="small" type="danger" plain @click="deleteCategory(row)">删除</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </article>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { platformApi } from '../../api/platform'

const categories = ref([])
const form = reactive({
  id: null,
  name: '',
  sortNo: 100
})

function resetForm() {
  Object.assign(form, {
    id: null,
    name: '',
    sortNo: 100
  })
}

async function loadCategories() {
  try {
    categories.value = await platformApi.admin.categories()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

function editCategory(row) {
  Object.assign(form, {
    id: row.id,
    name: row.name,
    sortNo: row.sortNo
  })
}

async function saveCategory() {
  if (!form.name.trim()) {
    ElMessage.warning('请填写分类名称')
    return
  }
  try {
    const payload = { name: form.name.trim(), sortNo: form.sortNo }
    if (form.id) {
      await platformApi.admin.updateCategory(form.id, payload)
      ElMessage.success('分类已更新')
    } else {
      await platformApi.admin.createCategory(payload)
      ElMessage.success('分类创建成功')
    }
    resetForm()
    await loadCategories()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function deleteCategory(row) {
  try {
    await ElMessageBox.confirm(`确认删除分类“${row.name}”吗？`, '删除确认', { type: 'warning' })
    await platformApi.admin.deleteCategory(row.id)
    ElMessage.success('分类已删除')
    await loadCategories()
  } catch (err) {
    if (err?.message && err.message !== 'cancel') {
      ElMessage.error(err.message)
    }
  }
}

onMounted(loadCategories)
</script>
