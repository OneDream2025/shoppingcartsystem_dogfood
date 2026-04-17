import request from '@/utils/request'

export function getCategoryTree() {
  return request({
    url: '/categories/tree',
    method: 'get'
  })
}

export function getProductPage(params) {
  return request({
    url: '/products/page',
    method: 'get',
    params
  })
}

export function getProductDetail(id) {
  return request({
    url: `/products/${id}`,
    method: 'get'
  })
}
