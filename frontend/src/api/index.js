import request from '@/utils/request'

export const userApi = {
  sendCode: (email) => request.post('/user/send-code', null, { params: { email } }),
  
  checkUsername: (username) => request.get('/user/check-username', { params: { username } }),
  
  checkEmail: (email) => request.get('/user/check-email', { params: { email } }),
  
  register: (data) => request.post('/user/register', data),
  
  login: (data) => request.post('/user/login', data),

  sendResetCode: (email) => request.post('/user/send-reset-code', null, { params: { email } }),

  resetPassword: (email, code, newPassword, confirmPassword) => 
    request.post('/user/reset-password', null, { 
      params: { email, code, newPassword, confirmPassword } 
    }),

  changePassword: (oldPassword, newPassword, confirmPassword) => 
    request.post('/user/change-password', null, { 
      params: { oldPassword, newPassword, confirmPassword } 
    })
}

export const nodeApi = {
  getNodes: (parentId) => request.get('/node/nodes', { params: { parentId } }),
  
  addNode: (data) => request.post('/node', data),
  
  updateNode: (id, data) => request.put(`/node/${id}`, data),
  
  deleteNode: (id) => request.delete(`/node/${id}`),
  
  getContent: (nodeId) => request.get(`/node-content/${nodeId}`),
  
  saveContent: (nodeId, content) => request.post(`/node-content/${nodeId}`, { content }),
  
  deleteContent: (nodeId) => request.delete(`/node-content/${nodeId}`),
  
  uploadImage: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/node-content/upload-image', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },
  
  uploadVideo: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/node-content/upload-video', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },
  
  addParentNode: (nodeId, data) => request.post(`/node/${nodeId}/add-parent`, data),

  clearCache: () => request.post('/node/clear-cache')
}

export const aiApi = {
  ask: (question) => request.post('/ai/ask', { question }),
  
  addDocument: (content) => request.post('/ai/add-document', content, {
    headers: {
      'Content-Type': 'text/plain'
    }
  })
}
