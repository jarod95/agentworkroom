<template>
  <BaseDialog
    :visible="visible"
    :title="isEdit ? '修改MCP' : '新增MCP'"
    width="720px"
    @update:visible="$emit('update:visible', $event)"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="120px"
    >
      <el-form-item label="名称" prop="name">
        <el-input
          v-model="formData.name"
          placeholder="请输入MCP名称"
          clearable
        />
      </el-form-item>

      <el-form-item label="传输协议" prop="transport">
        <el-radio-group v-model="formData.transport" @change="handleTransportChange">
          <el-radio value="stdio">stdio</el-radio>
          <el-radio value="sse">SSE</el-radio>
          <el-radio value="http">HTTP</el-radio>
        </el-radio-group>
      </el-form-item>

      <!-- ─── stdio 专属字段 ─── -->
      <template v-if="formData.transport === 'stdio'">
        <el-form-item label="执行命令" prop="command">
          <el-input
            v-model="formData.command"
            placeholder="如 npx、node、python 等"
            clearable
          />
        </el-form-item>

        <el-form-item label="命令参数" prop="args">
          <JsonEditor
            v-model="formData.args"
            height="180px"
          />
          <div class="mcp-form__hint">
            JSON 格式，如 ["--retry-times=2", "--connection-timeout=10"]
          </div>
        </el-form-item>

        <el-form-item label="环境变量" prop="env">
          <JsonEditor
            v-model="formData.env"
            height="180px"
          />
          <div class="mcp-form__hint">
            JSON 格式，如 {"API_KEY": "xxx", "DEBUG": "true"}
          </div>
        </el-form-item>
      </template>

      <!-- ─── sse / http 专属字段 ─── -->
      <template v-else>
        <el-form-item label="URL" prop="url">
          <el-input
            v-model="formData.url"
            placeholder="请输入 MCP 服务 URL，如 https://example.com/mcp"
            clearable
          />
        </el-form-item>

        <el-form-item label="请求头" prop="headers">
          <JsonEditor
            v-model="formData.headers"
            height="180px"
          />
          <div class="mcp-form__hint">
            JSON 格式，如 {"Authorization": "Bearer xxx"}
          </div>
        </el-form-item>

        <el-form-item label="查询参数" prop="queryParams">
          <JsonEditor
            v-model="formData.queryParams"
            height="180px"
          />
          <div class="mcp-form__hint">
            JSON 格式，如 {"key": "value"}
          </div>
        </el-form-item>
      </template>

      <el-divider />

      <!-- ─── 通用字段 ─── -->
      <el-form-item label="允许调用Tools" prop="toolsEnabled">
        <el-switch
          v-model="formData.toolsEnabled"
          inline-prompt
          active-text="是"
          inactive-text="否"
        />
      </el-form-item>

      <el-form-item label="超时时间" prop="timeout">
        <el-input-number
          v-model="formData.timeout"
          :min="1"
          :max="600"
          :step="5"
          placeholder="秒"
          style="width: 200px"
        />
        <span class="mcp-form__unit">秒</span>
      </el-form-item>

      <el-form-item label="连接超时" prop="initializationTimeout">
        <el-input-number
          v-model="formData.initializationTimeout"
          :min="1"
          :max="600"
          :step="5"
          placeholder="秒"
          style="width: 200px"
        />
        <span class="mcp-form__unit">秒</span>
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
import { addMcp, updateMcp } from '@/api/modules/business/mcp'
import type { McpRecord, McpDTO, McpTransport } from '@/api/modules/business/mcp'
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
  transport: 'stdio',
  command: '',
  args: '',
  env: '',
  url: '',
  headers: '',
  queryParams: '',
  toolsEnabled: true,
  timeout: undefined,
  initializationTimeout: undefined,
})

/** 校验 JSON 字符串 */
const validateJson = (field: string) => {
  return (_rule: any, value: string, callback: (err?: Error) => void) => {
    if (!value) {
      callback()
      return
    }
    try {
      JSON.parse(value)
      callback()
    } catch (e: any) {
      callback(new Error(`${field} JSON 格式错误：${e.message}`))
    }
  }
}

/** 校验 JSON 数组字符串 */
const validateJsonArray = (field: string) => {
  return (_rule: any, value: string, callback: (err?: Error) => void) => {
    if (!value) {
      callback()
      return
    }
    try {
      if (Array.isArray(JSON.parse(value))) {
        callback()
      } else {
        throw new TypeError('必须是数组')
      }
    } catch (e: any) {
      callback(new Error(`${field} JSON 格式错误：${e.message}`))
    }
  }
}

/** 动态校验规则：根据 transport 切换必填项 */
const formRules = computed<FormRules>(() => {
  const rules: FormRules = {
    name: [
      { required: true, message: '请输入MCP名称', trigger: 'blur' },
      { min: 1, max: 100, message: '长度在 1 到 100 个字符', trigger: 'blur' },
    ],
    transport: [
      { required: true, message: '请选择传输协议', trigger: 'change' },
    ],
  }

  if (formData.transport === 'stdio') {
    rules.command = [
      { required: true, message: '请输入执行命令', trigger: 'blur' },
      { min: 1, max: 100, message: '长度在 1 到 100 个字符', trigger: 'blur' },
    ]
    rules.args = [
      { validator: validateJsonArray('参数'), trigger: 'blur' },
      { max: 600, message: '长度不能超过 600 个字符', trigger: 'blur' },
    ]
    rules.env = [
      { validator: validateJson('环境变量'), trigger: 'blur' },
      { max: 600, message: '长度不能超过 600 个字符', trigger: 'blur' },
    ]
  } else {
    rules.url = [
      { required: true, message: '请输入URL', trigger: 'blur' },
      { min: 1, max: 200, message: '长度在 1 到 200 个字符', trigger: 'blur' },
    ]
    rules.headers = [
      { validator: validateJson('请求头'), trigger: 'blur' },
      { max: 600, message: '长度不能超过 600 个字符', trigger: 'blur' },
    ]
    rules.queryParams = [
      { validator: validateJson('查询参数'), trigger: 'blur' },
      { max: 600, message: '长度不能超过 600 个字符', trigger: 'blur' },
    ]
  }

  return rules
})

/** 切换传输协议时清空无关字段并重新校验 */
const handleTransportChange = () => {
  if (formData.transport === 'stdio') {
    formData.url = ''
    formData.headers = ''
    formData.queryParams = ''
  } else {
    formData.command = ''
    formData.args = ''
    formData.env = ''
  }
  formRef.value?.clearValidate()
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
          transport: props.data.transport,
          command: props.data.command ?? '',
          args: props.data.args ?? '',
          env: props.data.env ?? '',
          url: props.data.url ?? '',
          headers: props.data.headers ?? '',
          queryParams: props.data.queryParams ?? '',
          toolsEnabled: props.data.toolsEnabled ?? true,
          timeout: props.data.timeout,
          initializationTimeout: props.data.initializationTimeout,
        })
      } else {
        Object.assign(formData, {
          id: undefined,
          name: '',
          transport: 'stdio',
          command: '',
          args: '',
          env: '',
          url: '',
          headers: '',
          queryParams: '',
          toolsEnabled: true,
          timeout: undefined,
          initializationTimeout: undefined,
        })
      }
      formRef.value?.clearValidate()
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

  &__unit {
    margin-left: $spacing-sm;
    color: $color-text-secondary;
    font-size: $font-size-sm;
  }
}
</style>
