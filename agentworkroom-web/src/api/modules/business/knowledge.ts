import request from '@/api'

/** 知识库记录 */
export interface KnowledgeRecord {
  id: number
  name: string
  content: string
  llmModelId: number
}

/** 知识库 DTO */
export interface KnowledgeDTO {
  id?: number
  name: string
  content: string
  llmModelId: number
}

/** 查询所有知识库 */
export const getKnowledgeList = () =>
  request.get('/knowledge')

/** 根据ID查询知识库 */
export const getKnowledgeById = (id: number) =>
  request.get(`/knowledge/${id}`)

/** 新增知识库 */
export const addKnowledge = (data: KnowledgeDTO) =>
  request.post('/knowledge', data)

/** 修改知识库 */
export const updateKnowledge = (data: KnowledgeDTO) =>
  request.put('/knowledge', data)

/** 删除知识库 */
export const deleteKnowledge = (id: number) =>
  request.delete(`/knowledge/${id}`)
