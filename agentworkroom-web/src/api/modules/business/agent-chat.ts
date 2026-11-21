import request from '@/api'
import type { PageResult, PageParams } from '@/api/types/global'

/** 对话记录 */
export interface AgentChatRecord {
  id: number
  title: string
  content: string
  createTime: string
}

/** 对话 DTO */
export interface AgentChatDTO {
  id?: number
  title: string
  content?: string
}

/** 对话列表 */
export const getAgentChatList = (params: PageParams & Partial<AgentChatDTO>) =>
  request.get<PageResult<AgentChatRecord>>('/agent/chat/list', { params })

/** 对话详情 */
export const getAgentChatDetail = (id: number) =>
  request.get<AgentChatRecord>(`/agent/chat/${id}`)

/** 新增对话 */
export const addAgentChat = (data: AgentChatDTO) =>
  request.post('/agent/chat', data)

/** 修改对话 */
export const updateAgentChat = (data: AgentChatDTO) =>
  request.put('/agent/chat', data)

/** 删除对话 */
export const deleteAgentChat = (ids: number[]) =>
  request.delete(`/agent/chat/${ids.join(',')}`)
