export const ExpenseCategory = {
	FOOD: 'FOOD',
	TRANSPORT: 'TRANSPORT',
	CAREER: 'CAREER',
	HEALTH: 'HEALTH',
	LEISURE: 'LEISURE',
	HOME: 'HOME',
	SUBSCRIPTION: 'SUBSCRIPTION',
	OTHER: 'OTHER'
} as const

export type ExpenseCategory = typeof ExpenseCategory[keyof typeof ExpenseCategory]

export const ExpenseStatus = {
	PENDING: 'PENDING',
	PAID: 'PAID'
} as const

export type ExpenseStatus = typeof ExpenseStatus[keyof typeof ExpenseStatus];

export interface Expense {
	id: number
	name: string
	amount: number
	date: string
	category: ExpenseCategory
	status: ExpenseStatus
}

export interface ExpenseCreateRequest {
	name: string
	amount: number
	date: string
	category: ExpenseCategory
	status: ExpenseStatus
}

export interface ExpenseUpdateRequest {
	name?: string
	amount?: number
	date?: string
	category?: ExpenseCategory
	status?: ExpenseStatus
}

export interface ExpenseFilters {
	categories?: ExpenseCategory[]
	statuses?: ExpenseStatus[]
	dateFrom?: string
	dateTo?: string
}
