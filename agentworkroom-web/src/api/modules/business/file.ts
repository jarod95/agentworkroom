import request from '@/api'

/** 文件项 */
export interface FileItem {
  /** 文件名 */
  fileName: string
  /** 文件类型：file / directory */
  fileType: string //'file' | 'directory'
  /** 文件大小（字节） */
  fileSize: number
}

/** 获取文件列表 */
export const getFileList = (path?: string) =>
  request.get('/file/list', { params: { path } })
