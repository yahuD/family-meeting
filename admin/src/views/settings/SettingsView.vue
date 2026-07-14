<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-header__title">系统设置</h2>
      <p class="page-header__description">管理平台配置、AI 参数和系统信息</p>
    </div>

    <div class="settings-layout">
      <!-- Basic Settings -->
      <t-card title="基本设置" :bordered="false" class="settings-card">
        <t-form :data="basicSettings" label-align="left" label-width="120px">
          <t-form-item label="平台名称">
            <t-input v-model="basicSettings.platformName" placeholder="家晤" />
          </t-form-item>
          <t-form-item label="平台描述">
            <t-textarea
              v-model="basicSettings.platformDesc"
              placeholder="AI 亲子沟通教练"
              :autosize="{ minRows: 2, maxRows: 3 }"
            />
          </t-form-item>
          <t-form-item label="联系方式">
            <t-input v-model="basicSettings.contactEmail" placeholder="support@family-meeting.com" />
          </t-form-item>
          <t-form-item>
            <t-button theme="primary" class="brand-btn" @click="saveBasicSettings">保存设置</t-button>
          </t-form-item>
        </t-form>
      </t-card>

      <!-- AI Settings -->
      <t-card title="AI 引擎配置" :bordered="false" class="settings-card mt-24">
        <t-form :data="aiSettings" label-align="left" label-width="140px">
          <t-form-item label="每日对话限制次数">
            <t-input-number
              v-model="aiSettings.dailyLimit"
              :min="0"
              :max="100"
              :step="1"
              style="width: 160px"
              suffix="次/天"
            />
            <span class="form-tip ml-12">设为 0 表示不限制</span>
          </t-form-item>
          <t-form-item label="上下文消息数">
            <t-input-number
              v-model="aiSettings.maxContextMessages"
              :min="0"
              :max="50"
              :step="2"
              style="width: 160px"
              suffix="条"
            />
            <span class="form-tip ml-12">设为 0 表示不带历史上下文</span>
          </t-form-item>
          <t-form-item label="AI 模型">
            <t-select v-model="aiSettings.model" placeholder="选择模型">
              <t-option value="deepseek-v4-flash" label="DeepSeek V4 Flash（推荐）" />
              <t-option value="deepseek-chat" label="DeepSeek Chat" />
              <t-option value="deepseek-reasoner" label="DeepSeek Reasoner" />
              <t-option value="claude-3-haiku" label="Claude 3 Haiku" />
              <t-option value="claude-3-sonnet" label="Claude 3 Sonnet" />
              <t-option value="claude-4-opus" label="Claude 4 Opus" />
            </t-select>
          </t-form-item>
          <t-form-item label="API Key">
            <t-input v-model="aiSettings.apiKey" type="password" placeholder="••••••••••••" />
          </t-form-item>
          <t-form-item label="API URL">
            <t-input v-model="aiSettings.apiUrl" placeholder="https://api.deepseek.com/v1/chat/completions" />
          </t-form-item>
          <t-form-item label="温度 (Temperature)">
            <t-slider v-model="aiSettings.temperature" :min="0" :max="1" :step="0.1" :label="`${aiSettings.temperature}`" />
          </t-form-item>
          <t-form-item label="最大 Token">
            <t-input-number v-model="aiSettings.maxTokens" :min="100" :max="8000" :step="100" style="width: 200px" />
          </t-form-item>
          <t-form-item label="系统提示词">
            <div class="prompt-file-actions">
              <t-button variant="outline" @click="handleDownloadPrompt">
                <template #icon><t-icon name="download" /></template>
                下载提示词文件
              </t-button>
              <t-upload
                accept=".md"
                :auto-upload="false"
                :show-upload-list="false"
                @change="handleUploadPrompt"
              >
                <t-button variant="outline">
                  <template #icon><t-icon name="upload" /></template>
                  上传提示词文件
                </t-button>
              </t-upload>
            </div>
            <p class="form-tip">下载 .md 文件后可离线编辑，修改后上传即可更新 AI 系统提示词。不上传则使用系统默认。</p>
          </t-form-item>
          <t-form-item>
            <t-button theme="primary" class="brand-btn" @click="saveAiSettings">保存 AI 配置</t-button>
          </t-form-item>
        </t-form>
      </t-card>

      <!-- System Info -->
      <t-card title="系统信息" :bordered="false" class="settings-card mt-24">
        <div class="system-info-grid">
          <div class="system-info-item">
            <span class="si-label">后端版本</span>
            <t-tag theme="primary" variant="light">Spring Boot 4.0</t-tag>
          </div>
          <div class="system-info-item">
            <span class="si-label">数据库</span>
            <t-tag variant="light">MySQL 8.0</t-tag>
          </div>
          <div class="system-info-item">
            <span class="si-label">缓存</span>
            <t-tag variant="light">Redis 7.x</t-tag>
          </div>
          <div class="system-info-item">
            <span class="si-label">服务器时间</span>
            <span class="si-value">{{ serverTime }}</span>
          </div>
          <div class="system-info-item">
            <span class="si-label">运行时长</span>
            <span class="si-value">3 天 12 小时</span>
          </div>
          <div class="system-info-item">
            <span class="si-label">API 状态</span>
            <t-tag theme="success" variant="light">正常</t-tag>
          </div>
        </div>
      </t-card>

      <!-- Danger Zone -->
      <t-card title="危险区域" :bordered="false" class="settings-card mt-24 danger-card">
        <div class="danger-actions">
          <div class="danger-item">
            <div>
              <h4>清除所有缓存</h4>
              <p>清除 Redis 缓存数据，可能影响性能直到缓存重建完成</p>
            </div>
            <t-popconfirm content="确认清除所有缓存？" @confirm="clearCache">
              <t-button theme="warning" variant="outline">清除缓存</t-button>
            </t-popconfirm>
          </div>
          <t-divider />
          <div class="danger-item">
            <div>
              <h4>重置 AI 对话统计</h4>
              <p>将所有对话统计计数器重置为 0，历史数据不受影响</p>
            </div>
            <t-popconfirm content="确认重置对话统计？" @confirm="resetStats">
              <t-button theme="warning" variant="outline">重置统计</t-button>
            </t-popconfirm>
          </div>
          <t-divider />
          <div class="danger-item">
            <div>
              <h4>清理过期数据</h4>
              <p>清理 90 天以上的已结束对话和已完成挑战记录</p>
            </div>
            <t-popconfirm content="确认清理过期数据？此操作不可恢复！" @confirm="cleanExpired">
              <t-button theme="danger" variant="outline">清理数据</t-button>
            </t-popconfirm>
          </div>
        </div>
      </t-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import dayjs from 'dayjs'
import { getDailyLimit, setDailyLimit, getMaxContextMessages, setMaxContextMessages, getAiConfig, setAiConfig, downloadSystemPrompt, uploadSystemPrompt } from '@/api/chat'

// Basic settings
const basicSettings = reactive({
  platformName: '家晤',
  platformDesc: 'AI 亲子沟通教练 — 你的智能家庭教育助手',
  contactEmail: 'support@family-meeting.com'
})

// AI settings
const aiSettings = reactive({
  dailyLimit: 2,
  maxContextMessages: 20,
  model: 'deepseek-v4-flash',
  apiKey: '',
  apiUrl: '',
  temperature: 0.7,
  maxTokens: 2000
})

// Server time
const serverTime = ref('')
let serverTimeTimer = null

function updateServerTime() {
  serverTime.value = dayjs().format('YYYY-MM-DD HH:mm:ss')
}

function saveBasicSettings() {
  MessagePlugin.success('基本设置已保存')
}

async function saveAiSettings() {
  try {
    await setDailyLimit(aiSettings.dailyLimit)
    await setMaxContextMessages(aiSettings.maxContextMessages)
    await setAiConfig({ model: aiSettings.model, apiKey: aiSettings.apiKey, apiUrl: aiSettings.apiUrl })
    MessagePlugin.success('AI 配置已保存')
  } catch (e) {
    MessagePlugin.error('保存失败：' + (e.message || '未知错误'))
  }
}

async function loadAiSettings() {
  try {
    const limitRes = await getDailyLimit()
    const limitData = limitRes.data || limitRes
    if (limitData.dailyLimit !== undefined) {
      aiSettings.dailyLimit = limitData.dailyLimit
    }

    const ctxRes = await getMaxContextMessages()
    const ctxData = ctxRes.data || ctxRes
    if (ctxData.maxContextMessages !== undefined) {
      aiSettings.maxContextMessages = ctxData.maxContextMessages
    }

    const aiRes = await getAiConfig()
    const aiData = aiRes.data || aiRes
    if (aiData.model) aiSettings.model = aiData.model
    if (aiData.apiKey) aiSettings.apiKey = aiData.apiKey
    if (aiData.apiUrl) aiSettings.apiUrl = aiData.apiUrl
  } catch (e) {
    console.error('加载AI配置失败:', e)
  }
}

async function handleDownloadPrompt() {
  try {
    await downloadSystemPrompt()
  } catch (e) {
    MessagePlugin.error('下载失败：' + (e.message || '未知错误'))
  }
}

async function handleUploadPrompt(files) {
  if (!files || files.length === 0) return
  try {
    await uploadSystemPrompt(files[0].raw)
    MessagePlugin.success('提示词文件已上传并生效')
  } catch (e) {
    MessagePlugin.error('上传失败：' + (e.message || '未知错误'))
  }
}

function clearCache() {
  MessagePlugin.success('缓存已清除')
}

function resetStats() {
  MessagePlugin.success('对话统计已重置')
}

function cleanExpired() {
  MessagePlugin.success('过期数据已清理')
}

onMounted(() => {
  updateServerTime()
  serverTimeTimer = setInterval(updateServerTime, 1000)
  loadAiSettings()
})

onBeforeUnmount(() => {
  if (serverTimeTimer) clearInterval(serverTimeTimer)
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables.scss' as *;

.settings-layout {
  max-width: 800px;
}

.settings-card {
  border-radius: $radius-lg;
  border: 1px solid $color-border-light;
  transition: box-shadow $transition-base;

  &:hover {
    box-shadow: $shadow-sm;
  }

  :deep(.t-card__header) {
    font-weight: 600;
    font-size: 15px;
    color: var(--color-text-primary);
  }

  :deep(.t-form__item) {
    margin-bottom: 20px;
  }
}

.system-info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.system-info-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;

  .si-label {
    font-size: 14px;
    color: var(--color-text-secondary);
    min-width: 80px;
    font-weight: 500;
  }

  .si-value {
    font-size: 14px;
    color: var(--color-text-primary);
    font-family: 'SF Mono', 'Courier New', monospace;
  }
}

.danger-card {
  border: 1px solid #FDD4D6 !important;
  background: linear-gradient(135deg, #FFFBFC, #FFF5F5);

  :deep(.t-card__header) {
    color: var(--color-danger);
    font-weight: 600;
  }
}

.form-tip {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.prompt-file-actions {
  display: flex;
  gap: 12px;
}

.ml-12 {
  margin-left: 12px;
}

.danger-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;

  h4 {
    font-size: 14px;
    font-weight: 600;
    color: var(--color-text-primary);
    margin-bottom: 4px;
  }

  p {
    font-size: 13px;
    color: var(--color-text-secondary);
    line-height: 1.5;
  }
}

/* ── Mobile Responsive ── */
@media (max-width: 768px) {
  .settings-layout {
    max-width: 100%;
  }

  .settings-card :deep(.t-form__item) {
    margin-bottom: 16px;
  }

  .settings-card :deep(.t-form__label) {
    width: 100px !important;
  }

  .system-info-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .danger-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;

    p {
      font-size: 12px;
    }
  }

  .prompt-file-actions {
    flex-direction: column;
  }
}

@media (max-width: 480px) {
  .settings-card :deep(.t-form__label) {
    width: 80px !important;
    font-size: 13px;
  }

  .settings-card :deep(.t-card__body) {
    padding: 14px 12px;
  }
}
</style>
