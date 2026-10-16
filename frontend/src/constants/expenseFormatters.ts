import { ExpenseCategory, ExpenseStatus } from "../types/expense";

export const categoryLabels: Record<ExpenseCategory, string> = {
	[ExpenseCategory.FOOD]: 'Alimentação',
	[ExpenseCategory.TRANSPORT]: 'Transporte',
	[ExpenseCategory.CAREER]: 'Carreira',
	[ExpenseCategory.HEALTH]: 'Saúde',
	[ExpenseCategory.LEISURE]: 'Lazer',
	[ExpenseCategory.HOME]: 'Casa',
	[ExpenseCategory.SUBSCRIPTION]: 'Assinaturas',
	[ExpenseCategory.OTHER]: 'Outros'
}

export const statusLabels: Record<ExpenseStatus, string> = {
	[ExpenseStatus.PAID]: 'Pago',
	[ExpenseStatus.PENDING]: 'Pendente',
}

const currencyFormater = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

export function formatCurrency(value: number): string {
	return currencyFormater.format(value)
}

export function formatDate(isoDate: string): string {
	const [year, month, day] = isoDate.split('-')
	return `${day}/${month}/${year}`
}

export const statusColors: Record<ExpenseStatus, string> = {
	[ExpenseStatus.PAID]: 'green',
	[ExpenseStatus.PENDING]: 'red',
}

export const categoryOptions = Object.values(ExpenseCategory).map((category) => ({
	value: category,
	label: categoryLabels[category]
}))

export const statusOptions = Object.values(ExpenseStatus).map((status) => ({
	value: status,
	label: statusLabels[status]
}))
