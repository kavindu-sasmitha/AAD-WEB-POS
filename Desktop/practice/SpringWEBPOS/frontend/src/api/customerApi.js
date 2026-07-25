import axiosClient from './axiosClient'

const BASE = '/customer'

export const getAllCustomers = () => axiosClient.get(BASE).then((res) => res.data)

export const saveCustomer = (customerDto) => axiosClient.post(BASE, customerDto).then((res) => res.data)

export const updateCustomer = (customerDto) => axiosClient.put(BASE, customerDto).then((res) => res.data)

// NOTE: your CustomerController's @DeleteMapping has no "/{id}" in the path yet
// (it only reads @PathVariable String id with mapping "/api/v1/customer").
// Update it to: @DeleteMapping("/{id}")  ->  then this call will work as-is.
export const deleteCustomer = (id) => axiosClient.delete(`${BASE}/${id}`).then((res) => res.data)
