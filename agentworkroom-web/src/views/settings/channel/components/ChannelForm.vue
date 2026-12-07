<template>
  <BaseDialog
    :visible="visible"
    :title="isEdit ? '修改通信' : '新增通信'"
    width="640px"
    @update:visible="$emit('update:visible', $event)"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="140px"
    >
      <el-form-item label="名称" prop="name">
        <el-input
          v-model="formData.name"
          placeholder="请输入通信名称，如 开放实时通信"
          clearable
        />
      </el-form-item>
      <el-form-item label="协议/服务商" prop="provider">
        <el-input
          v-model="formData.provider"
          placeholder="如 XMPP"
          clearable
        />
      </el-form-item>
      <el-form-item label="介绍" prop="descript">
        <el-input
          v-model="formData.descript"
          type="textarea"
          :rows="3"
          placeholder="请输入介绍"
          clearable
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="$emit('update:visible', false)">取消</el-button>
      <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
        确定
      </el-button>
    </template>
  </BaseDialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { addChannel, updateChannel } from '@/api/modules/business/channel'
import type { ChannelRecord, ChannelDTO } from '@/api/modules/business/channel'
import BaseDialog from '@/components/BaseDialog/index.vue'

const props = defineProps<{
  visible: boolean
  data?: ChannelRecord
}>()

const emit = defineEmits<{
  'update:visible': [val: boolean]
  success: []
}>()

const isEdit = computed(() => !!props.data?.id)

const formRef = ref<FormInstance>()
const submitLoading = ref(false)

const formData = reactive<ChannelDTO>({
  name: '',
  provider: '',
  descript: '',
})

const formRules: FormRules = {
  name: [{ required: true, message: '请输入通信名称', trigger: 'blur' }],
  provider: [{ required: true, message: '请输入协议/服务商', trigger: 'blur' }],
  descript: [{ required: true, message: '请输入介绍', trigger: 'blur' }],
}

// 弹窗打开时填充数据
watch(
  () => props.visible,
  (val) => {
    if (val) {
      if (props.data) {
        Object.assign(formData, {
          id: props.data.id,
          name: props.data.name,
          provider: props.data.provider,
          descript: props.data.descript,
        })
      } else {
        Object.assign(formData, {
          id: undefined,
          name: '',
          provider: '',
          descript: '',
        })
      }
    }
  }
)

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateChannel(formData)
      ElMessage.success('修改成功')
    } else {
      await addChannel(formData)
      ElMessage.success('新增成功')
    }
    emit('update:visible', false)
    emit('success')
  } finally {
    submitLoading.value = false
  }
}
</script>