import request from './request'

export const getTaskPage = (params) => {
    return request.get('/tasks', { params })
}

export const createTaskApi = (data) => {
    return request.post('/tasks', data)
}

export const updateTaskApi = (id, data) => {
    return request.put(`/tasks/${id}`, data)
}

export const deleteTaskApi = (id) => {
    return request.delete(`/tasks/${id}`)
}

export const getTaskDetail = (id) => {
    return request.get(`/tasks/${id}`)
}

export const markTaskDone = (id) => {
    return request.put(`/tasks/${id}/done`)
}