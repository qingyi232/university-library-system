import request from './request'

export default {
  getSettings() {
    return request.get('/system/settings')
  },

  updateSettings(data) {
    return request.put('/system/settings', data)
  }
}
