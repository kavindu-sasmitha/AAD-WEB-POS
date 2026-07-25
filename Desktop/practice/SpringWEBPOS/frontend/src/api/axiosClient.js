import axios from 'axios'

// Backend base URL — change the port here if your Spring Boot app runs on a different one.
const axiosClient = axios.create({
  baseURL: 'http://localhost:8080/api/v1',
  headers: {
    'Content-Type': 'application/json'
  }
})

export default axiosClient
