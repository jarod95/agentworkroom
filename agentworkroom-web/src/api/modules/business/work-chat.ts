import request from '@/api'

/** 工作记录 */
export interface WorkChatRecord {
  id: number
  name: string
  workroomId: number
  createdAt: string
}

/** 工作聊天内容记录 */
export interface WorkChatContentRecord {
  id: number
  workChatId: number
  role: 'user' | 'assistant' | 'system'
  userId: string
  content: string
  textContent: string
  taskId?: string
  createdAt: string
  answerWorkChatContentId?: number,
  approveNeed: boolean,
  approveResult: boolean
}

/** 新增工作参数 */
export interface WorkChatDTO {
  name: string
  workroomId: number
}

/** 新增工作聊天内容参数 */
export interface WorkChatContentDTO {
  workChatId: number
  role: string
  textContent: string
  userId?: string
  taskId?: string
}

/** 查询所有工作 */
export const getWorkChatList = () =>
  request.get('/work-chat')

/** 查询最近10条工作 */
export const getWorkChatTop10 = () =>
  request.get('/work-chat/top10')

/** 根据ID查询工作 */
export const getWorkChatById = (id: number) =>
  request.get(`/work-chat/${id}`)

/** 新增工作 */
export const addWorkChat = (data: WorkChatDTO) =>
  request.post('/work-chat', data)

/** 删除工作（级联删除聊天内容） */
export const deleteWorkChat = (id: number) =>
  request.delete(`/work-chat/${id}`)

/** 根据工作室ID查询工作 */
export const getWorkChatByWorkroomId = (workroomId: number) =>
  request.get(`/work-chat/by-workroom/${workroomId}`)

/** 根据工作聊天ID查询所有聊天内容 */
export const getWorkChatContents = (workChatId: number) =>
  request.get(`/work-chat-content/by-chat/${workChatId}`)

/** 根据工作聊天内容ID查询聊天内容（回复） */
export const getAnswerWorkChatContent = (workChatContentId: number) =>
  request.get(`/work-chat-content/by-chat-answer/${workChatContentId}`)

/** 新增工作聊天内容 */
export const addWorkChatContent = (data: WorkChatContentDTO) =>
  request.post('/work-chat-content', data)
