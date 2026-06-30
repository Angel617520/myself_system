import axios from 'axios'

const request = axios.create({
    baseURL: 'http://localhost:8080',
    timeout: 10000,
    withCredentials: true
})

request.interceptors.response.use(
    (response) => {
        if (response.data && response.data.code !== 200) {
            return Promise.reject({
                response: {
                    data: response.data
                }
            })
        }

        return response
    },
    (error) => {
        return Promise.reject(error)
    }
)

export default request
