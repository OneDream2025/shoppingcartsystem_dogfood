import request from '@/utils/request'

export function createOrder(data) {
  return request({
    url: '/orders/create',
    method: 'post',
    data
  })
}

export function getOrderPage(params) {
  return request({
    url: '/orders/page',
    method: 'get',
    params
  })
}

export function getOrderDetail(id) {
  return request({
    url: `/orders/${id}`,
    method: 'get'
  })
}

export function cancelOrder(id) {
  return request({
    url: `/orders/cancel/${id}`,
    method: 'put'
  })
}
