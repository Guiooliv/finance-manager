import { http } from './http';
import type { Expense, ExpenseCreateRequest, ExpenseUpdateRequest, ExpenseFilters } from '../types/expense';
import type { PageResponse } from '../types/pagination'

export const expenseApi = {
	findAll: (token: string, filters: ExpenseFilters = {}) => {
		const params = new URLSearchParams()

		Object.entries(filters).forEach(([chave, valor]) => {
			if (valor === undefined || valor === null || valor === "") return

			if (Array.isArray(valor)) {
				valor.forEach((v) => params.append(chave, String(v)))
			} else {
				params.set(chave, String(valor))
			}
		})
		const query = params.toString()

		const path = query ? `/expenses?${query}` : '/expenses'

		return http.get<PageResponse<Expense>>(path, token)
	},
	create: (data: ExpenseCreateRequest, token: string) => http.post<Expense>('/expenses', data, token),
	update: (id: number, data: ExpenseUpdateRequest, token: string) => http.patch<Expense>(`/expenses/${id}`, data, token),
	remove: (id: number, token: string) => http.delete(`/expenses/${id}`, token),
}
