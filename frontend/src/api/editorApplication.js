import request from './request'

export function applyEditor(data) {
  return request.post('/editor-applications', data)
}

export function listAllApplications() {
  return request.get('/editor-applications')
}

export function listMyApplications() {
  return request.get('/editor-applications/mine')
}

export function approveApplication(id, data) {
  return request.put(`/editor-applications/${id}/approve`, data || {})
}

export function rejectApplication(id, data) {
  return request.put(`/editor-applications/${id}/reject`, data || {})
}
