/** 分页参数 */
export interface PageParams {
  pageNum: number
  pageSize: number
}

/** 分页结果 */
export interface PageResult<T = any> {
  list: T[]
  total: number
  pageNum: number
  pageSize: number
}

/** 通用响应 */
export interface ApiResult<T = any> {
  code: number
  message: string
  data: T
}
