export interface PageQuery {
  page: number
  pageSize: number
  [key: string]: any
}

export interface PageResult<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

export interface ApiResult<T = any> {
  code: number
  message: string
  data: T
}
