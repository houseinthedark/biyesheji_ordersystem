import request from './index'
import type { PageQuery, PageResult } from './types'
import { MOCK_MODE, mockRequest, mockPageResult, mockCategories, mockProducts } from './mock'
import { toBool } from './normalizers'

export interface Category {
  id: string
  name: string
  icon: string
  sort: number
  isActive: boolean
  productCount: number
}

export interface ProductSpec {
  name: string
  options: string[]
}

export interface MemberPrice {
  level: number
  levelName: string
  discount: number
}

export interface Product {
  id: string
  categoryId: string
  categoryName: string
  name: string
  image: string
  images: string[]
  description: string
  originalPrice: number
  currentPrice: number
  memberPrices: MemberPrice[]
  specs: ProductSpec[]
  extras: { name: string; price: number }[]
  stock: number
  sales: number
  isActive: boolean
  sort: number
  createdAt: string
}

export interface ProductQuery extends PageQuery {
  categoryId?: string
  name?: string
  isActive?: boolean
}

function toArray<T = any>(value: unknown): T[] {
  if (Array.isArray(value)) return value as T[]
  if (typeof value === 'string') {
    const text = value.trim()
    if (!text) return []
    try {
      const parsed = JSON.parse(text)
      return Array.isArray(parsed) ? parsed : []
    } catch {
      return []
    }
  }
  return []
}

function normalizeProduct(item: any): Product {
  return {
    ...item,
    isActive: toBool(item?.isActive),
    specs: toArray(item?.specs),
    extras: toArray(item?.extras),
    images: toArray(item?.images),
  } as Product
}

export function getCategories() {
  if (MOCK_MODE) {
    return mockRequest<Category[]>(mockCategories)
  }
  return request.get<any, Category[]>('/products/categories').then((list) =>
    (list || []).map((item: any) => ({ ...item, isActive: toBool(item?.isActive) })),
  )
}

export function createCategory(data: Partial<Category>) {
  if (MOCK_MODE) {
    return mockRequest({ id: 'c' + Date.now(), ...data })
  }
  return request.post('/products/categories', data)
}

export function updateCategory(id: string, data: Partial<Category>) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/products/categories/${id}`, data)
}

export function deleteCategory(id: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.delete(`/products/categories/${id}`)
}

export function getProducts(params: ProductQuery) {
  if (MOCK_MODE) {
    let filtered = [...mockProducts]
    if (params.categoryId) {
      filtered = filtered.filter(p => p.categoryId === params.categoryId)
    }
    if (params.name) {
      filtered = filtered.filter(p => p.name.includes(params.name!))
    }
    if (params.isActive !== undefined) {
      filtered = filtered.filter(p => p.isActive === params.isActive)
    }
    return mockRequest(mockPageResult(filtered, filtered.length, params.page, params.pageSize))
  }
  return request.get<any, PageResult<Product>>('/products', { params }).then((res) => ({
    ...res,
    list: (res?.list || []).map((item: any) => normalizeProduct(item)),
  }))
}

export function getProduct(id: string) {
  if (MOCK_MODE) {
    return mockRequest<Product>(mockProducts.find(p => p.id === id) || mockProducts[0])
  }
  return request.get<any, Product>(`/products/${id}`).then((item: any) => normalizeProduct(item))
}

export function createProduct(data: Partial<Product>) {
  if (MOCK_MODE) {
    return mockRequest({ id: 'p' + Date.now(), ...data })
  }
  return request.post('/products', data)
}

export function updateProduct(id: string, data: Partial<Product>) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/products/${id}`, data)
}

export function deleteProduct(id: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.delete(`/products/${id}`)
}

export function updateStock(id: string, stock: number) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/products/${id}/stock`, { stock })
}

export function toggleProductActive(id: string, isActive: boolean) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/products/${id}/active`, { isActive })
}
