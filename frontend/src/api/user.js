import request from './request'

export const registerApi = (data) => {
    return request.post('/users/register', data)
}

export const loginApi = (data) => {
    return request.post('/users/login', data)
}

export const logoutApi = () => {
    return request.post('/users/logout')
}

export const getCurrentUserApi = () => {
    return request.get('/users/me')
}
