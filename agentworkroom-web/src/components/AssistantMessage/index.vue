<template>
  <ContentBlockView v-if="appStore.showAllContent"  :content-blocks="message.content"></ContentBlockView>
  <TextMessage v-else :text-content="message.textContent"></TextMessage>
  <div v-if="message.approveNeed" style="clear:both; float:right; margin-right: 20px; margin-top: 26px;">
    <template v-if="message.approveResult==null">
      <el-popconfirm
        title="确定要通过吗？"
        placement="bottom-end"
        confirm-button-text="确定"
        cancel-button-text="取消"
        @confirm="doConfirm(true)"
      >
        <template #reference>
          <el-button style="float: right;margin-left: 20px;" type="success" :loading="loading">通过</el-button>
        </template>
      </el-popconfirm>
      <el-popconfirm
        title="确定要拒绝吗？"
        placement="bottom-end"
        confirm-button-text="确定"
        cancel-button-text="取消"
        @confirm="doConfirm(false)"
      >
        <template #reference>
          <el-button type="warning" :loading="loading">拒绝</el-button>
        </template>
      </el-popconfirm>
    </template>
    <el-alert v-else :title="message.approveResult?'已通过':'已拒绝'" :type="message.approveResult?'success':'warning'" :closable="false" effect="dark" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import ContentBlockView from '@/components/ContentBlockView/index.vue'
import TextMessage from './TextMessage.vue'
import { useAppStore } from '@/store/modules/app'
import sseRequests from '@/utils/sseRequests'
import { bus } from '@/utils/bus'

const appStore = useAppStore()
const loading = ref<boolean>(false)

const props = defineProps<{
  message: any
}>()

const doConfirm = async (result:boolean) => {
  loading.value=true
  bus.emit("work-chat:confirm")
  sseRequests.request('work-chat',
    props.message.workChatId,
    props.message.answerWorkChatContentId,
    '/api/work-chat-content/by-chat-answer/confirm/'
    + props.message.id
    + '?approve=' + result
  )

}

const chatFinish = async (sse: any) => {
  if (sse.id == props.message.workChatId) {
    loading.value = false
  }
}

// ─── 初始化 ───
onMounted(() => {
  if (sseRequests.isSending("work-chat", props.message.workChatId)) {
    loading.value = true
  }
  bus.on('work-chat:finish', (sse) => chatFinish(sse) )
})

onUnmounted(() => {
  bus.off('work-chat:finish')
})

</script>
