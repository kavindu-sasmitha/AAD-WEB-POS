import axiosClient from './axiosClient'

const BASE = '/order'

export const placeOrder = (orderDto) => axiosClient.post(BASE, orderDto).then((res) => res.data)
