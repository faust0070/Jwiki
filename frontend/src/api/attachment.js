import request from './request'

export function listAttachments(articleId) {
  return request.get('/attachments', { params: { articleId } })
}

export function uploadAttachment(file, articleId) {
  const formData = new FormData()
  formData.append('file', file)
  if (articleId) formData.append('articleId', articleId)
  return request.post('/attachments/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function deleteAttachment(id) {
  return request.delete(`/attachments/${id}`)
}
