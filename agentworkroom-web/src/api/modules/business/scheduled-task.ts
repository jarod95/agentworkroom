import request from '@/api'

/** 时间类型 */
export type ScheduledTaskTimeType = 'CRON' | 'INTERVAL' | 'ONE_TIME'

/** 执行状态 */
export type ScheduledTaskStatus = 'RUNNING' | 'SUCCESS' | 'FAILED'

/** 定时任务记录 */
export interface ScheduledTaskRecord {
  id: number
  /** 名称 */
  name: string
  /** 工作室ID */
  workroomId: number
  /** 任务内容 */
  taskContent: string
  /** 时间类型 */
  timeType: ScheduledTaskTimeType
  /** 时间设定（CRON表达式 / 间隔秒数 / 一次性时间 yyyy-MM-dd HH:mm:ss） */
  timeConfig: string
  /** 是否启用 */
  enabled: boolean
  /** 上次执行时间 */
  lastExecAt?: string
  /** 下次执行时间 */
  nextExecAt?: string
  createdAt: string
}

/** 定时任务执行历史记录 */
export interface ScheduledTaskHistoryRecord {
  id: number
  /** 定时任务ID */
  taskId: number
  /** 执行产生的工作聊天ID */
  workChatId?: number
  /** 执行状态 */
  status: ScheduledTaskStatus
  /** 错误信息 */
  errorMsg?: string
  /** 开始时间 */
  startedAt: string
  /** 结束时间 */
  finishedAt?: string
}

/** 定时任务 DTO */
export interface ScheduledTaskDTO {
  id?: number
  name: string
  workroomId: number
  taskContent: string
  timeType: ScheduledTaskTimeType
  timeConfig: string
  enabled: boolean
}

/** 查询所有定时任务 */
export const getScheduledTaskList = () =>
  request.get('/scheduled-task')

/** 根据ID查询定时任务 */
export const getScheduledTaskById = (id: number) =>
  request.get(`/scheduled-task/${id}`)

/** 根据工作室ID查询定时任务 */
export const getScheduledTaskByWorkroomId = (workroomId: number) =>
  request.get(`/scheduled-task/by-workroom/${workroomId}`)

/** 新增定时任务 */
export const addScheduledTask = (data: ScheduledTaskDTO) =>
  request.post('/scheduled-task', data)

/** 修改定时任务 */
export const updateScheduledTask = (data: ScheduledTaskDTO) =>
  request.put('/scheduled-task', data)

/** 删除定时任务 */
export const deleteScheduledTask = (id: number) =>
  request.delete(`/scheduled-task/${id}`)

/** 启用/停用定时任务 */
export const toggleScheduledTask = (id: number, enabled: boolean) =>
  request.put(`/scheduled-task/${id}/toggle?enabled=${enabled}`)

/** 立即执行一次定时任务 */
export const runScheduledTaskNow = (id: number) =>
  request.post(`/scheduled-task/${id}/run`)

/** 查询定时任务执行历史 */
export const getScheduledTaskHistory = (id: number) =>
  request.get(`/scheduled-task/${id}/history`)

/** 查询所有执行历史 */
export const getAllScheduledTaskHistory = () =>
  request.get('/scheduled-task/history/all')

/** 清除指定定时任务的执行历史 */
export const clearScheduledTaskHistory = (id: number) =>
  request.delete(`/scheduled-task/${id}/history`)