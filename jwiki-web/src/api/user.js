import request from './request'

export const userApi = {
  getList(params) { return request.get('/users', { params }) },
  update(id, data) { return request.put(`/users/${id}`, data) },
  toggleStatus(id) { return request.put(`/users/${id}/status`) },
}
