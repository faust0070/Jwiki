import request from './request'

export function getCurrentUser() {
  return request.get('/users/me')
}

export function updateProfile(data) {
  return request.put('/users/me', data)
}

export function listUsers(params) {
  return request.get('/users', { params })
}

export function updateUserRole(id, role) {
  return request.put(`/users/${id}/role`, { role })
}

export function deleteUser(id) {
  return request.delete(`/users/${id}`)
}
