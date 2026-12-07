<template>
  <div class="channel-settings">
    <!-- 左侧：通信列表 -->
    <div class="channel-settings__channels">
      <div class="channel-settings__channels-header">
        <span class="channel-settings__channels-title">通信</span>
        <!-- el-button type="primary" size="small" @click="handleAddChannel">
          <el-icon><Plus /></el-icon>
          <span>新增</span>
        </el-button -->
      </div>
      <div class="channel-settings__channels-list" v-loading="channelLoading">
        <div
          v-for="item in channelList"
          :key="item.id"
          class="channel-settings__channel-item"
          :class="{ 'channel-settings__channel-item--active': activeChannelId === item.id }"
          @click="handleSelectChannel(item)"
        >
          <div class="channel-settings__channel-name">{{ item.name }}</div>
          <div class="channel-settings__channel-provider">{{ item.provider }}</div>
        </div>
        <el-empty v-if="!channelLoading && channelList.length === 0" description="暂无通信" :image-size="60" />
      </div>
    </div>

    <!-- 右侧：通信详情 + 提供商列表 -->
    <div class="channel-settings__detail" v-if="activeChannel">
      <!-- 上部：通信属性 -->
      <div class="channel-settings__info">
        <div class="channel-settings__info-header">
          <h3 class="channel-settings__info-title">
            <el-icon><ChatLineRound /></el-icon>
            <span>{{ activeChannel.name }}</span>
            <small>{{ activeChannel.provider }}</small>
          </h3>
          <!-- el-button type="primary" :loading="saveLoading" @click="handleSave">
            <el-icon><Check /></el-icon>
            <span>保存</span>
          </el-button-->
        </div>
        <div class="channel-settings__info-form">
          {{activeChannel.descript}}
        </div>
        <!-- el-form :model="channelForm" label-width="140px" class="channel-settings__info-form">
          <el-form-item label="名称">
            <el-input
              v-model="channelForm.name"
              placeholder="请输入通信名称，如 开放实时通信"
              clearable
              disabled
            />
          </el-form-item>
          <el-form-item label="协议/服务商">
            <el-input
              v-model="channelForm.provider"
              placeholder="如 XMPP"
              clearable
              disabled
            />
          </el-form-item>
          <el-form-item label="介绍">
            <el-input
              v-model="channelForm.descript"
              type="textarea"
              :rows="3"
              placeholder="请输入介绍"
              clearable
              disabled
            />
          </el-form-item>
        </el-form -->
      </div>

      <!-- 下部：提供商列表 -->
      <div class="channel-settings__providers">
        <div class="channel-settings__providers-header">
          <h3 class="channel-settings__providers-title">
            <el-icon><List /></el-icon>
            <span>提供商列表</span>
          </h3>
          <el-button type="primary" @click="handleAddProvider">
            <el-icon><Plus /></el-icon>
            <span>新增提供商</span>
          </el-button>
        </div>

        <el-table
          v-loading="providerLoading"
          :data="providerList"
          border
          stripe
          class="channel-settings__providers-table"
        >
          <el-table-column prop="host" label="服务器域名" min-width="160" />
          <el-table-column prop="port" label="端口" width="100" align="center" />
          <el-table-column prop="username" label="用户名" min-width="120" />
          <el-table-column label="工作项目" min-width="140">
            <template #default="{ row }">
              {{ getWorkChatName(row.workChatId) }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.enabled ? 'success' : 'info'" size="small">
                {{ row.enabled ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="140" fixed="right" align="center">
            <template #default="{ row }">
              <el-button link type="primary" @click="handleEditProvider(row)">修改</el-button>
              <el-button link type="danger" @click="handleDeleteProvider(row)">删除</el-button>
            </template>
          </el-table-column>
          <template #empty>
            <el-empty description="暂无提供商，点击「新增提供商」添加" :image-size="80" />
          </template>
        </el-table>
      </div>
    </div>

    <!-- 右侧空状态 -->
    <div v-else class="channel-settings__empty">
      <el-empty description="请从左侧选择一个通信" :image-size="120" />
    </div>

    <!-- 通信新增/修改弹窗 -->
    <ChannelForm
      :visible="channelDialogVisible"
      :data="channelDialogData"
      @update:visible="handleChannelDialogClose"
      @success="fetchChannelList"
    />

    <!-- 提供商新增/修改弹窗 -->
    <ChannelProviderForm
      :visible="providerDialogVisible"
      :data="providerDialogData"
      :channel-id="activeChannelId"
      @update:visible="handleProviderDialogClose"
      @success="fetchProviderList"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Connection, Check, List, Plus, ChatLineRound } from '@element-plus/icons-vue'
import {
  getChannelList,
  updateChannel,
  deleteChannel,
  getChannelProviderList,
  deleteChannelProvider,
} from '@/api/modules/business/channel'
import type { ChannelRecord, ChannelProviderRecord } from '@/api/modules/business/channel'
import { getWorkChatList } from '@/api/modules/business/work-chat'
import type { WorkChatRecord } from '@/api/modules/business/work-chat'
import ChannelForm from './components/ChannelForm.vue'
import ChannelProviderForm from './components/ChannelProviderForm.vue'

// ─── 通信列表 ───
const channelLoading = ref(false)
const channelList = ref<ChannelRecord[]>([])
const activeChannelId = ref<number>(0)

const activeChannel = computed(() => {
  return channelList.value.find((c) => c.id === activeChannelId.value) ?? null
})

const fetchChannelList = async () => {
  channelLoading.value = true
  try {
    const res: any = await getChannelList()
    const list: ChannelRecord[] = res.data ?? res ?? []
    channelList.value = list
    // 默认选中第一个
    if (list.length > 0) {
      handleSelectChannel(list[0])
    }
  } finally {
    channelLoading.value = false
  }
}

const handleSelectChannel = (item: ChannelRecord) => {
  activeChannelId.value = item.id
  channelForm.name = item.name ?? ''
  channelForm.provider = item.provider ?? ''
  channelForm.descript = item.descript ?? ''
  fetchProviderList()
}

// ─── 通信属性 ───
const saveLoading = ref(false)
const channelForm = reactive({
  name: '',
  provider: '',
  descript: '',
})

const handleSave = async () => {
  if (!activeChannelId.value) return
  saveLoading.value = true
  try {
    await updateChannel({
      id: activeChannelId.value,
      name: channelForm.name,
      provider: channelForm.provider,
      descript: channelForm.descript,
    })
    ElMessage.success('保存成功')
    // 更新本地列表
    const channel = channelList.value.find((c) => c.id === activeChannelId.value)
    if (channel) {
      channel.name = channelForm.name
      channel.provider = channelForm.provider
      channel.descript = channelForm.descript
    }
  } finally {
    saveLoading.value = false
  }
}

// ─── 项目工作选项 ───
const workChatOptions = ref<WorkChatRecord[]>([])

const fetchWorkChatOptions = async () => {
  try {
    const res: any = await getWorkChatList()
    workChatOptions.value = res.data ?? res ?? []
  } catch {
    workChatOptions.value = []
  }
}

const getWorkChatName = (workChatId?: number): string => {
  if (!workChatId) return '-'
  const item = workChatOptions.value.find((w) => w.id === workChatId)
  return item?.name ?? '-'
}

// ─── 提供商列表 ───
const providerLoading = ref(false)
const providerList = ref<ChannelProviderRecord[]>([])

const fetchProviderList = async () => {
  if (!activeChannelId.value) return
  providerLoading.value = true
  try {
    const res: any = await getChannelProviderList()
    const list: ChannelProviderRecord[] = res.data ?? res ?? []
    // 过滤出当前通信的提供商
    providerList.value = list.filter((p) => p.channelId === activeChannelId.value)
  } finally {
    providerLoading.value = false
  }
}

// ─── 通信弹窗 ───
const channelDialogVisible = ref(false)
const channelDialogData = ref<ChannelRecord | undefined>(undefined)

const handleAddChannel = () => {
  channelDialogData.value = undefined
  channelDialogVisible.value = true
}

const handleChannelDialogClose = () => {
  channelDialogVisible.value = false
  channelDialogData.value = undefined
}

// ─── 提供商弹窗 ───
const providerDialogVisible = ref(false)
const providerDialogData = ref<ChannelProviderRecord | undefined>(undefined)

const handleAddProvider = () => {
  providerDialogData.value = undefined
  providerDialogVisible.value = true
}

const handleEditProvider = (row: any) => {
  providerDialogData.value = row as ChannelProviderRecord
  providerDialogVisible.value = true
}

const handleProviderDialogClose = () => {
  providerDialogVisible.value = false
  providerDialogData.value = undefined
}

const handleDeleteProvider = (row: any) => {
  const provider = row as ChannelProviderRecord
  ElMessageBox.confirm(`确定删除提供商「${provider.host}」吗？`, '提示', {
    type: 'warning',
  }).then(async () => {
    await deleteChannelProvider(provider.id)
    ElMessage.success('删除成功')
    fetchProviderList()
  }).catch(() => {})
}

// ─── 初始化 ───
onMounted(() => {
  fetchWorkChatOptions()
  fetchChannelList()
})
</script>

<style lang="scss" scoped>
.channel-settings {
  display: flex;
  height: 100%;
  gap: $spacing-lg;

  // ─── 左侧通信列表 ───
  &__channels {
    width: 220px;
    flex-shrink: 0;
    background: $color-bg-container;
    border-radius: $border-radius-lg;
    box-shadow: $shadow-sm;
    display: flex;
    flex-direction: column;
    overflow: hidden;

    &-header {
      padding: $spacing-md;
      border-bottom: 1px solid $color-border-lighter;
      display: flex;
      align-items: center;
      justify-content: space-between;
    }

    &-title {
      font-size: $font-size-sm;
      font-weight: 600;
      color: $color-text-secondary;
      text-transform: uppercase;
      letter-spacing: 1px;
    }

    &-list {
      flex: 1;
      overflow-y: auto;
      padding: $spacing-sm;
    }
  }

  &__channel-item {
    padding: $spacing-sm $spacing-md;
    margin-bottom: $spacing-xs;
    border-radius: $border-radius-md;
    cursor: pointer;
    transition: all 0.2s;

    &:hover {
      background: $color-bg-hover;
    }

    &--active {
      background: rgba($color-primary, 0.1);
    }
  }

  &__channel-name {
    font-size: $font-size-base;
    font-weight: 500;
    color: $color-text-primary;
    margin-bottom: 2px;
  }

  &__channel-provider {
    font-size: $font-size-xs;
    color: $color-text-secondary;
  }

  // ─── 右侧详情 ───
  &__detail {
    flex: 1;
    overflow-y: auto;
    display: flex;
    flex-direction: column;
    gap: $spacing-lg;
  }

  &__empty {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  &__info {
    background: $color-bg-container;
    border-radius: $border-radius-lg;
    box-shadow: $shadow-sm;
    padding: $spacing-lg;

    &-header {
      @include flex-between;
      margin-bottom: $spacing-lg;
    }

    &-title {
      display: flex;
      align-items: center;
      gap: $spacing-sm;
      font-size: $font-size-md;
      font-weight: 600;
      color: $color-text-primary;
    }

    &-form {
      max-width: 600px;
    }
  }

  &__providers {
    background: $color-bg-container;
    border-radius: $border-radius-lg;
    box-shadow: $shadow-sm;
    padding: $spacing-lg;

    &-header {
      @include flex-between;
      margin-bottom: $spacing-md;
    }

    &-title {
      display: flex;
      align-items: center;
      gap: $spacing-sm;
      font-size: $font-size-md;
      font-weight: 600;
      color: $color-text-primary;
    }

    &-table {
      width: 100%;
    }
  }
}
</style>
