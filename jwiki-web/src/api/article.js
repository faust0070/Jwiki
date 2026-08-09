import request from './request'

export const articleApi = {
  getList(params) { return request.get('/articles', { params }) },
  search(params) { return request.get('/articles/search', { params }) },
  getById(id) { return request.get(`/articles/${id}`) },
  create(data) { return request.post('/articles', data) },
  update(id, data) { return request.put(`/articles/${id}`, data) },
  delete(id) { return request.delete(`/articles/${id}`) },
  getVersions(id) { return request.get(`/articles/${id}/versions`) },
  getVersionDetail(vId) { return request.get(`/articles/versions/${vId}`) },
  rollback(id, vId) { return request.post(`/articles/${id}/rollback/${vId}`) },
}
