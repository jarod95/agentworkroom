<template>
  <BaseDialog
    :visible="visible"
    :title="isEdit ? '修改MCP' : '新增MCP'"
    width="640px"
    @update:visible="$emit('update:visible', $event)"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
      <el-form-item label="名称" prop="name">
        <el-input
          v-model="formData.name"
          placeholder="请输入MCP名称"
          clearable
        />
      </el-form-item>

      <el-form-item label="类型" prop="type">
        <el-radio-group v-model="formData.type">
          <el-radio value="http">Streamable HTTP</el-radio>
          <el-radio value="sse">SSE</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="URL" prop="url">
        <el-input
          v-model="formData.url"
          placeholder="请输入 MCP 服务 URL"
          clearable
        />
      </el-form-item>

      <el-form-item label="Header" prop="headerMap">
        <JsonEditor
          v-model="formData.headerMap"
          height="220px"
        />
        <div class="mcp-form__hint">
          请输入 JSON 格式的 Header，如 {"Authorization": "Bearer xxx"}
        </div>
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
import { ElMessage, type FormInstance } from 'element-plus'
import { addMcp, updateMcp } from '@/api/modules/business/mcp'
import type { McpRecord, McpDTO } from '@/api/modules/business/mcp'
import BaseDialog from '@/components/BaseDialog/index.vue'
import JsonEditor from '@/components/JsonEditor/index.vue'

const props = defineProps<{
  visible: boolean
  data?: McpRecord
}>()

const emit = defineEmits<{
  'update:visible': [val: boolean]
  success: []
}>()

const isEdit = computed(() => !!props.data?.id)

const formRef = ref<FormInstance>()
const submitLoading = ref(false)

const formData = reactive<McpDTO>({
  name: '',
  type: 'http',
  url: '',
  headerMap: '',
})

/** 校验 Header 是否为合法 JSON */
const validateHeaderMap = (_rule: any, value: string, callback: (err?: Error) => void) => {
  if (!value) {
    callback()
    return
  }
  try {
    JSON.parse(value)
    callback()
  } catch (e: any) {
    callback(new Error(`JSON 格式错误：${e.message}`))
  }
}

const formRules = {
  name: [
    { required: true, message: '请输入MCP名称', trigger: 'blur' },
    { min: 1, max: 100, message: '长度在 1 到 100 个字符', trigger: 'blur' },
  ],
  type: [
    { required: true, message: '请选择类型', trigger: 'change' },
  ],
  url: [
    { required: true, message: '请输入URL', trigger: 'blur' },
    { min: 1, max: 200, message: '长度在 1 到 200 个字符', trigger: 'blur' },
  ],
  headerMap: [
    { validator: validateHeaderMap, trigger: 'blur' },
  ],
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
          type: props.data.type,
          url: props.data.url,
          headerMap: props.data.headerMap ?? '',
        })
      } else {
        Object.assign(formData, {
          id: undefined,
          name: '',
          type: 'http',
          url: '',
          headerMap: '',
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
      await updateMcp(formData)
      ElMessage.success('修改成功')
    } else {
      await addMcp(formData)
      ElMessage.success('新增成功')
    }
    emit('update:visible', false)
    emit('success')
  } finally {
    submitLoading.value = false
  }
}
</script>

<style lang="scss" scoped>
.mcp-form {
  &__hint {
    color: $color-text-secondary;
    font-size: $font-size-xs;
    line-height: 1.5;
    margin-top: $spacing-xs;
  }
}
</style>
