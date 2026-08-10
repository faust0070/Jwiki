import request from './request'

export const authApi = {
  login(data) { return request.post('/auth/login', data) },
  register(data) { return request.post('/auth/register', data) },
  getInfo() { return request.get('/auth/info') },
  updateProfile(data) { return request.put('/auth/profile', data) },
  changePassword(data) { return request.put('/auth/password', data) },
  logout() { return request.post('/auth/logout') },
  refresh(data) { return request.post('/auth/refresh', data) },
}
