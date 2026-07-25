import axiosClient from './axiosClient'

const BASE = '/item'

export const getAllItems = () => axiosClient.get(`${BASE}/all`).then((res) => res.data)

export const saveItem = (itemDto) => axiosClient.post(BASE, itemDto).then((res) => res.data)

export const updateItem = (itemDto) => axiosClient.put(BASE, itemDto).then((res) => res.data)

// NOTE: same as CustomerController — add "/{id}" to your @DeleteMapping in ItemController
// so it becomes @DeleteMapping("/{id}") for this call to reach it.
export const deleteItem = (id) => axiosClient.delete(`${BASE}/${id}`).then((res) => res.data)
