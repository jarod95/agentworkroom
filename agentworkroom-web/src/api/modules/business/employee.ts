import request from '@/api'

/** 员工记录 */
export interface EmployeeRecord {
  id: number
  name: string
  position: string
  descript: string
  llmModelId: number
  prompt: string
  defaultTemperature: number
  defaultTopP: number
}

/** 员工 DTO */
export interface EmployeeDTO {
  id?: number
  name: string
  position: string
  descript?: string
  llmModelId: number
  prompt: string
  defaultTemperature?: number
  defaultTopP?: number
}

/** 查询所有员工 */
export const getEmployeeList = () =>
  request.get('/employee')

/** 根据ID查询员工 */
export const getEmployeeById = (id: number) =>
  request.get(`/employee/${id}`)

/** 新增员工 */
export const addEmployee = (data: EmployeeDTO) =>
  request.post('/employee', data)

/** 修改员工 */
export const updateEmployee = (data: EmployeeDTO) =>
  request.put('/employee', data)

/** 删除员工 */
export const deleteEmployee = (id: number) =>
  request.delete(`/employee/${id}`)
