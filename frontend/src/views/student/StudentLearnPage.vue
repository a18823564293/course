<template>
  <div class="page-stack">
    <section class="page-hero">
      <div>
        <p class="section-kicker">LEARNING CENTER</p>
        <h2>学习和下载终于回到一个专门的学习页。</h2>
        <p>这里负责播放资源、下载文件和同步学习进度，市场页和订单页就不用再背这部分复杂度了。</p>
      </div>
      <div class="page-hero-actions">
        <span class="status-pill">可学习资源 {{ resources.length }}</span>
        <span class="status-pill">可下载资源 {{ downloadableCount }}</span>
      </div>
    </section>

    <section class="glass-panel page-table">
      <div class="toolbar-row">
        <div>
          <p class="section-kicker">RESOURCE LIST</p>
          <h2>可学习资源</h2>
        </div>
        <div class="inline-actions">
          <el-input v-model="keyword" placeholder="搜索课程或资源标题" clearable style="width: 240px" />
          <el-button plain @click="loadResources">刷新资源</el-button>
        </div>
      </div>

      <el-table :data="filteredResources" border>
        <el-table-column prop="courseName" label="课程" min-width="160" />
        <el-table-column prop="title" label="标题" min-width="180" />
        <el-table-column prop="fileName" label="文件名" min-width="220" />
        <el-table-column label="来源" width="100">
          <template #default="{ row }">
            <el-tag :type="row.accessType === 'PURCHASE' ? 'success' : 'warning'">
              {{ row.accessType === 'PURCHASE' ? '已购' : 'VIP' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下载" width="100">
          <template #default="{ row }">
            <el-tag :type="row.canDownload ? 'success' : 'info'">{{ row.canDownload ? '可下' : '不可' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="进度" min-width="160">
          <template #default="{ row }">
            <el-progress :percentage="toPercent(row.progressPercent)" :stroke-width="10" />
          </template>
        </el-table-column>
        <el-table-column prop="lastWatchedAt" label="最近学习" min-width="160" />
        <el-table-column label="操作" width="190">
          <template #default="{ row }">
            <el-space>
              <el-button size="small" type="primary" @click="playResource(row)">播放</el-button>
              <el-button size="small" :disabled="!row.canDownload" @click="downloadResource(row)">下载</el-button>
            </el-space>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="previewVisible" :title="previewTitle" width="72%" destroy-on-close>
      <video
        v-if="previewType === 'video'"
        :key="previewKey"
        ref="playerRef"
        :src="previewUrl"
        controls
        style="width: 100%; max-height: 72vh"
        @timeupdate="onPlayerTimeUpdate"
        @loadedmetadata="onPlayerLoadedMetadata"
        @ended="onPlayerEnded"
      />
      <audio
        v-else-if="previewType === 'audio'"
        :key="previewKey"
        ref="playerRef"
        :src="previewUrl"
        controls
        style="width: 100%"
        @timeupdate="onPlayerTimeUpdate"
        @loadedmetadata="onPlayerLoadedMetadata"
        @ended="onPlayerEnded"
      />
      <iframe v-else-if="previewType === 'document'" :src="previewUrl" style="width: 100%; height: 72vh; border: 0" />
      <div v-else>该文件类型暂不支持内嵌预览，请点击下载。</div>
      <template #footer>
        <el-button @click="closePreview">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { platformApi } from '../../api/platform'
import { extractFileName, triggerBlobDownload } from '../../utils/file'
import { toPercent } from '../../utils/format'

const keyword = ref('')
const resources = ref([])

const previewVisible = ref(false)
const previewTitle = ref('资源预览')
const previewUrl = ref('')
const previewType = ref('file')
const previewKey = ref(0)
const playerRef = ref(null)
const currentPlayingResource = ref(null)
const lastSyncedSeconds = ref(0)
const syncingProgress = ref(false)

const downloadableCount = computed(() => resources.value.filter((item) => item.canDownload).length)
const filteredResources = computed(() => {
  const search = keyword.value.trim().toLowerCase()
  if (!search) return resources.value
  return resources.value.filter((item) => {
    const source = `${item.courseName || ''} ${item.title || ''} ${item.fileName || ''}`.toLowerCase()
    return source.includes(search)
  })
})

function clearPreviewUrl() {
  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
    previewUrl.value = ''
  }
}

function detectPreviewType(contentType = '', fileName = '') {
  const type = contentType.toLowerCase()
  const name = fileName.toLowerCase()
  if (type.startsWith('video/') || /\.(mp4|webm|mov|m4v)$/i.test(name)) return 'video'
  if (type.startsWith('audio/') || /\.(mp3|wav|aac|ogg)$/i.test(name)) return 'audio'
  if (type.includes('pdf') || type.includes('text/') || /\.(pdf|html|htm|txt)$/i.test(name)) return 'document'
  return 'file'
}

function applyProgressToLocal(progress) {
  if (!progress || !progress.resourceId) return
  resources.value = resources.value.map((item) => {
    if (item.id !== progress.resourceId) return item
    return {
      ...item,
      watchedSeconds: progress.watchedSeconds,
      durationSeconds: progress.durationSeconds,
      progressPercent: progress.progressPercent,
      completed: progress.completed,
      lastWatchedAt: progress.lastWatchedAt
    }
  })
}

async function loadResources() {
  try {
    resources.value = await platformApi.student.resources()
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function syncLearningProgress(force = false) {
  if (!currentPlayingResource.value) return
  if (previewType.value !== 'video' && previewType.value !== 'audio') return
  if (syncingProgress.value) return

  const player = playerRef.value
  if (!player) return

  const watchedSeconds = Math.floor(player.currentTime || 0)
  const durationSeconds = Math.floor(player.duration || 0)
  if (!force && watchedSeconds - lastSyncedSeconds.value < 10) return

  syncingProgress.value = true
  try {
    const result = await platformApi.student.updateLearningProgress(currentPlayingResource.value.id, {
      watchedSeconds,
      durationSeconds: durationSeconds > 0 ? durationSeconds : 0
    })
    lastSyncedSeconds.value = watchedSeconds
    applyProgressToLocal(result)
  } catch {
    // ignore transient sync failures
  } finally {
    syncingProgress.value = false
  }
}

function onPlayerLoadedMetadata() {
  const player = playerRef.value
  if (!player || !currentPlayingResource.value) return
  const resumeSeconds = Number(currentPlayingResource.value.watchedSeconds || 0)
  if (resumeSeconds > 0 && Number.isFinite(player.duration) && player.duration > resumeSeconds + 5) {
    try {
      player.currentTime = resumeSeconds
    } catch {
      // ignore
    }
  }
}

function onPlayerTimeUpdate() {
  syncLearningProgress(false)
}

function onPlayerEnded() {
  syncLearningProgress(true)
}

function closePreview() {
  previewVisible.value = false
}

async function playResource(resource) {
  if (!resource.canPlay) {
    ElMessage.warning('当前资源不可播放')
    return
  }
  try {
    const response = await platformApi.student.playResourceBlob(resource.id)
    clearPreviewUrl()
    previewUrl.value = URL.createObjectURL(response.data)
    previewType.value = detectPreviewType(response.headers['content-type'] || resource.contentType || '', resource.fileName || '')
    previewTitle.value = `${resource.courseName} / ${resource.title}`
    previewKey.value += 1
    currentPlayingResource.value = resource
    lastSyncedSeconds.value = Number(resource.watchedSeconds || 0)
    previewVisible.value = true
  } catch (err) {
    ElMessage.error(err.message)
  }
}

async function downloadResource(resource) {
  if (!resource.canDownload) {
    ElMessage.warning('仅已购买课程可下载，VIP 仅支持在线观看')
    return
  }
  try {
    const response = await platformApi.student.downloadResourceBlob(resource.id)
    const fileName = extractFileName(response.headers['content-disposition'] || '') || resource.fileName || `resource-${resource.id}`
    triggerBlobDownload(response.data, fileName)
    ElMessage.success('下载开始')
  } catch (err) {
    ElMessage.error(err.message)
  }
}

watch(previewVisible, (visible) => {
  if (!visible) {
    syncLearningProgress(true)
    clearPreviewUrl()
    currentPlayingResource.value = null
  }
})

onMounted(loadResources)

onBeforeUnmount(() => {
  syncLearningProgress(true)
  clearPreviewUrl()
})
</script>
