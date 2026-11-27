import request from '@/api'

/** 工作记录 */
export interface WorkChatRecord {
  id: number
  name: string
  workroomId: number
  createdAt: string
}

/** 新增工作参数 */
export interface WorkChatDTO {
  name: string
  workroomId: number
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
