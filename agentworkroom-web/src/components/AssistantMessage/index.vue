<template>
  <ContentBlockView v-if="appStore.showAllContent"  :content-blocks="message.content"></ContentBlockView>
  <TextMessage v-else :text-content="message.textContent"></TextMessage>
  <div v-if="message.approveNeed" style="clear:both; float:right; margin-right: 20px; margin-top: 16px;">
      <el-popconfirm
        title="确定要通过吗？"
        placement="bottom-end"
        confirm-button-text="确定"
        cancel-button-text="取消"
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
      >
        <template #reference>
          <el-button type="warning" :loading="loading">拒绝</el-button>
        </template>
      </el-popconfirm>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import ContentBlockView from '@/components/ContentBlockView/index.vue'
import TextMessage from './TextMessage.vue'
import { useAppStore } from '@/store/modules/app'
const appStore = useAppStore()
const loading = ref<boolean>(false)

const props = defineProps<{
  message: any
}>()

const doConfirm = (result:boolean) => {
  loading.value=true
  try {

  } catch(err) {
    loading.value=false
  }
}

</script>
