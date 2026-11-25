import request from '@/api'

/** 对话记录 */
export interface AgentChatRecord {
  id: number
  name: string
  llmModelId: number
  /** 角色（提示词） */
  prompt?: string
  createdAt: string
}

/** 对话内容记录 */
export interface AgentChatContentRecord {
  id: number
  agentChatId: number
  role: 'user' | 'assistant' | 'system'
  userId: string
  content: string
  textContent: string
  createdAt: string
  answerAgentChatContentId?: number
}

/** 新增对话参数 */
export interface AgentChatDTO {
  name: string
  llmModelId: number
  /** 角色（提示词） */
  prompt?: string
}

/** 新增对话内容参数 */
export interface AgentChatContentDTO {
  agentChatId: number
  role: string
  textContent: string
  userId?: string
}

/** 查询所有对话 */
export const getAgentChatList = () =>
  request.get('/agent-chat')

/** 查询最近10条对话 */
export const getAgentChatTop10 = () =>
  request.get('/agent-chat/top10')

/** 根据ID查询对话 */
export const getAgentChatById = (id: number) =>
  request.get(`/agent-chat/${id}`)

/** 新增对话（同时创建首条用户消息） */
export const addAgentChat = (data: AgentChatDTO) =>
  request.post('/agent-chat', data)

/** 删除对话（级联删除聊天内容） */
export const deleteAgentChat = (id: number) =>
  request.delete(`/agent-chat/${id}`)

/** 根据对话ID查询所有聊天内容 */
export const getAgentChatContents = (agentChatId: number) =>
  request.get(`/agent-chat-content/by-chat/${agentChatId}`)

/** 根据智能体聊天内容ID查询聊天内容 */
export const getAnswerAgentChatContent = (agentChatContentId: number) =>
  request.get(`/agent-chat-content/by-chat-answer/${agentChatContentId}`)

/** 新增聊天内容 */
export const addAgentChatContent = (data: AgentChatContentDTO) =>
  request.post('/agent-chat-content', data)
