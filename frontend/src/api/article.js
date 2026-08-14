import request from './request'

export function listArticles(params) {
  return request.get('/articles', { params })
}

export function getArticle(id) {
  return request.get(`/articles/${id}`)
}

export function createArticle(data) {
  return request.post('/articles', data)
}

export function updateArticle(id, data) {
  return request.put(`/articles/${id}`, data)
}

export function deleteArticle(id) {
  return request.delete(`/articles/${id}`)
}

export function getArticleVersions(id) {
  return request.get(`/articles/${id}/versions`)
}

export function listComments(articleId) {
  return request.get(`/articles/${articleId}/comments`)
}

export function createComment(articleId, data) {
  return request.post(`/articles/${articleId}/comments`, data)
}

export function deleteComment(id) {
  return request.delete(`/comments/${id}`)
}
