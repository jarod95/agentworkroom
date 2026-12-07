import request from '@/api'

/** 通信记录 */
export interface ChannelRecord {
  id: number
  name: string
  provider: string
  descript: string
}

/** 通信 DTO */
export interface ChannelDTO {
  id?: number
  name?: string
  provider?: string
  descript?: string
}

/** 通信提供商记录 */
export interface ChannelProviderRecord {
  id: number
  channelId: number
  host: string
  port: number
  username: string
  password: string
  workChatId: number
  enabled: boolean
}

/** 通信提供商 DTO */
export interface ChannelProviderDTO {
  id?: number
  channelId: number
  host: string
  port?: number
  username?: string
  password?: string
  workChatId?: number
  enabled?: boolean
}

/** 查询所有通信 */
export const getChannelList = () =>
  request.get('/channel')

/** 根据ID查询通信 */
export const getChannelById = (id: number) =>
  request.get(`/channel/${id}`)

/** 新增通信 */
export const addChannel = (data: ChannelDTO) =>
  request.post('/channel', data)

/** 修改通信 */
export const updateChannel = (data: ChannelDTO) =>
  request.put('/channel', data)

/** 删除通信 */
export const deleteChannel = (id: number) =>
  request.delete(`/channel/${id}`)

/** 查询所有通信提供商 */
export const getChannelProviderList = () =>
  request.get('/channel-provider')

/** 根据ID查询通信提供商 */
export const getChannelProviderById = (id: number) =>
  request.get(`/channel-provider/${id}`)

/** 新增通信提供商 */
export const addChannelProvider = (data: ChannelProviderDTO) =>
  request.post('/channel-provider', data)

/** 修改通信提供商 */
export const updateChannelProvider = (data: ChannelProviderDTO) =>
  request.put('/channel-provider', data)

/** 删除通信提供商 */
export const deleteChannelProvider = (id: number) =>
  request.delete(`/channel-provider/${id}`)