import { Group, Paper, Stack, Title, Button, Table, Text, Badge, Center, Loader, Alert } from '@mantine/core'
import { IconPlus } from '@tabler/icons-react'
import { useEffect, useState } from 'react'
import { useAuth } from '../auth/AuthContext'
import { expenseApi } from '../api/expenses'
import type { Expense } from '../types/expense'
import type { PageResponse } from '../types/pagination'

import { categoryLabels, statusLabels, formatCurrency, formatDate, statusColors } from '../constants/expenseFormatters'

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

	const rows = expensesPage?.content.map((expense) => (
		<Table.Tr key={expense.id}>
			<Table.Td>{expense.name}</Table.Td>
			<Table.Td>{categoryLabels[expense.category]}</Table.Td>
			<Table.Td>{formatDate(expense.date)}</Table.Td>
			<Table.Td>
				<Badge color={statusColors[expense.status]}>
					{statusLabels[expense.status]}
				</Badge>
			</Table.Td>
			<Table.Td>{formatCurrency(expense.amount)}</Table.Td>
		</Table.Tr>
	))

	return (
		<Stack gap="lg">
			<Group justify="space-between">
				<div>
					<Title>Despesas</Title>
					<Text c="dimmed" size="sm">
						Gerencie suas despesas e acompanhe seus gastos.
					</Text>
				</div>

				<Button leftSection={<IconPlus size={18} />}>
					Nova despesa
				</Button>
			</Group>
			<Paper withBorder>
				{loading ? (
					<Center py="xl">
						<Loader />
					</Center>
				) : error ? (
					<Alert color="red">
						{error}
					</Alert>
				) : expensesPage?.content.length === 0 ? (
					<Center py="xl">
						<Stack align="center" gap="xs">
							<Text fw={500}>
								Nenhuma despesa encontrada
							</Text>

							<Text size="sm" c="dimmed">
								Cadastre sua primeira despesa para começar.
							</Text>
						</Stack>
					</Center>
				) : (
					<Table.ScrollContainer minWidth={700}>
						<Table highlightOnHover>
							<Table.Thead>
								<Table.Tr>
									<Table.Th>Nome</Table.Th>
									<Table.Th>Categoria</Table.Th>
									<Table.Th>Data</Table.Th>
									<Table.Th>Status</Table.Th>
									<Table.Th>Valor</Table.Th>
								</Table.Tr>
							</Table.Thead>

							<Table.Tbody>
								{rows}
							</Table.Tbody>
						</Table>
					</Table.ScrollContainer>
				)}
			</Paper>
		</Stack>
	)

}

export default ExpensesPage
