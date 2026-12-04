import request from '@/api'

/** 大模型供应商记录 */
export interface LlmRecord {
  id: number
  name: string
  provider: string
  baseUrl: string
  apiKey: string
  timeoutSeconds: number
}

/** 大模型供应商 DTO */
export interface LlmDTO {
  id?: number
  name?: string
  provider?: string
  baseUrl: string
  apiKey?: string
  timeoutSeconds?: number
}

/** 大模型记录 */
export interface LlmModelRecord {
  id: number
  llmId: number
  modelId: string
  contextWindow: number
  maxOutputTokens: number
  visionSupported: boolean
  audioInputSupported: boolean
  videoInputSupported: boolean
  thinkingSupported: boolean
  embeddingSupported: boolean
  streamSupported: boolean
  functionCallingSupported: boolean
}

/** 大模型 DTO */
export interface LlmModelDTO {
  id?: number
  llmId: number
  modelId: string
  contextWindow?: number
  maxOutputTokens?: number
  visionSupported?: boolean
  audioInputSupported?: boolean
  videoInputSupported?: boolean
  thinkingSupported?: boolean
  embeddingSupported?: boolean
  streamSupported?: boolean
  functionCallingSupported?: boolean
}

/** 查询所有大模型供应商 */
export const getLlmList = () =>
  request.get('/llm')

/** 根据ID查询大模型供应商 */
export const getLlmById = (id: number) =>
  request.get(`/llm/${id}`)

/** 修改大模型供应商 */
export const updateLlm = (data: LlmDTO) =>
  request.put('/llm', data)

/** 查询所有大模型 */
export const getLlmModelList = () =>
  request.get('/llm-model')

/** 根据ID查询大模型 */
export const getLlmModelById = (id: number) =>
  request.get(`/llm-model/${id}`)

/** 根据大模型供应商ID查询所有模型 */
export const getLlmModelListByLlmId = (llmId: number) =>
  request.get(`/llm-model/by-llm/${llmId}`)

/** 根据大模型供应商ID检测支持的所有模型 */
export const getLlmModelDiscoverByLlmId = (llmId: number) =>
  request.get(`/llm-model/discover-llm/${llmId}`)

/** 新增大模型 */
export const addLlmModel = (data: LlmModelDTO) =>
  request.post('/llm-model', data)

/** 修改大模型 */
export const updateLlmModel = (data: LlmModelDTO) =>
  request.put('/llm-model', data)

/** 删除大模型 */
export const deleteLlmModel = (id: number) =>
  request.delete(`/llm-model/${id}`)
