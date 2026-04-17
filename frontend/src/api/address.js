import request from '@/utils/request'

export function getAddressList() {
  return request({
    url: '/addresses/list',
    method: 'get'
  })
}

export function getAddressDetail(id) {
  return request({
    url: `/addresses/${id}`,
    method: 'get'
  })
}

export function addAddress(data) {
  return request({
    url: '/addresses/add',
    method: 'post',
    data
  })
}

export function updateAddress(data) {
  return request({
    url: '/addresses/update',
    method: 'put',
    data
  })
}

export function deleteAddress(id) {
  return request({
    url: `/addresses/${id}`,
    method: 'delete'
  })
}

export function setDefaultAddress(id) {
  return request({
    url: `/addresses/default/${id}`,
    method: 'put'
  })
}
