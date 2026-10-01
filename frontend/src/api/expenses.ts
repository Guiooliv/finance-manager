import { http } from './http';
import type { Expense, ExpenseCreateRequest, ExpenseUpdateRequest } from '../types/expense';
import type { PageResponse } from '../types/pagination'

export const expenseApi = {
	findAll: (token: string) => http.get<PageResponse<Expense>>('/expenses', token),
	create: (data: ExpenseCreateRequest, token: string) => http.post<Expense>('/expenses', data, token),
	update: (id: number, data: ExpenseUpdateRequest, token: string) => http.patch<Expense>(`/expenses/${id}`, data, token),
	remove: (id: number, token: string) => http.delete(`/expenses/${id}`, token),
}
