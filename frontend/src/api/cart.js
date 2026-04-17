import request from '@/utils/request'

export function getCartList() {
  return request({
    url: '/cart/list',
    method: 'get'
  })
}

export function getCartTotal() {
  return request({
    url: '/cart/total',
    method: 'get'
  })
}

export function addToCart(data) {
  return request({
    url: '/cart/add',
    method: 'post',
    data
  })
}

export function updateCart(data) {
  return request({
    url: '/cart/update',
    method: 'put',
    data
  })
}

export function deleteCart(cartId) {
  return request({
    url: `/cart/${cartId}`,
    method: 'delete'
  })
}

export function selectAll(selected) {
  return request({
    url: '/cart/select-all',
    method: 'put',
    data: { selected }
  })
}
