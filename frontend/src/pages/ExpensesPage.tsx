import { Title } from '@mantine/core'
import { useEffect, useState } from 'react'
import { useAuth } from '../auth/AuthContext'
import { expenseApi } from '../api/expenses'
import type { Expense } from '../types/expense'
import type { PageResponse } from '../types/pagination'

function ExpensesPage() {
	const { token } = useAuth()

	const [expensesPage, setExpensesPage] =
		useState<PageResponse<Expense> | null>(null)

	const [loading, setLoading] = useState(true)

	const [error, setError] = useState<string | null>(null)


	useEffect(() => {
		if (!token) {
			return
		}

		async function loadExpenses() {
			setLoading(true)
			setError(null)

			try {
				const response = await expenseApi.findAll(token)

				setExpensesPage(response)
			} catch {
				setError('Não foi possível carregar as despesas.')
			} finally {
				setLoading(false)
			}
		}



		loadExpenses()
	}, [token])
}

export default ExpensesPage
