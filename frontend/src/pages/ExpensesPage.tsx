import {
	Group, Paper, Stack, Title, Button, Table, Text, Badge, Center, Loader, Alert, SimpleGrid, Pagination, ActionIcon,
	Menu,
} from '@mantine/core'
import { DateInput } from '@mantine/dates'
import { IconDotsVertical, IconPencil, IconTrash, IconPlus } from '@tabler/icons-react'
import { useEffect, useState } from 'react'
import { useAuth } from '../auth/AuthContext'
import { expenseApi } from '../api/expenses'
import type { Expense, ExpenseFilters } from '../types/expense'
import type { PageResponse } from '../types/pagination'
import { MultiFilter } from '../components/MultiFilter'
import { categoryOptions, statusOptions } from '../constants/expenseFormatters'
import { useDisclosure } from '@mantine/hooks';
import { categoryLabels, statusLabels, formatCurrency, formatDate, statusColors } from '../constants/expenseFormatters'
import ExpenseFormModal from '../components/ExpenseFormModal';
import DeleteFormModal from '../components/DeleteExpenseModal'

function ExpensesPage() {
	const { token } = useAuth()
	const [expensesPage, setExpensesPage] = useState<PageResponse<Expense> | null>(null)
	const [loading, setLoading] = useState(true)
	const [error, setError] = useState<string | null>(null)
	const [filters, setFilters] = useState<ExpenseFilters>({})
	const [appliedFilters, setAppliedFilters] = useState<ExpenseFilters>({})
	const [currentPage, setCurrentPage] = useState(0)
	const [opened, { open, close }] = useDisclosure(false)
	const [refreshKey, setRefreshKey] = useState(0)
	const [selectedExpense, setSelectedExpense] = useState<Expense | null>(null)
	const [expenseToDelete, setExpenseToDelete] = useState<Expense | null>(null)
	const [deleteOpened, { open: openDelete, close: closeDelete }] = useDisclosure(false)

	useEffect(() => {
		if (!token) {
			return
		}

		async function loadExpenses(authToken: string, queryFilters: ExpenseFilters = {}, page = 0) {
			setLoading(true)
			setError(null)

			try {
				const response = await expenseApi.findAll(authToken, queryFilters, page)
				setExpensesPage(response)
			} catch (err) {
				console.error(err)
				setError('Não foi possível carregar as despesas.')
			} finally {
				setLoading(false)
			}
		}
		loadExpenses(token, appliedFilters, currentPage)
	}, [token, appliedFilters, currentPage, refreshKey])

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
			<Table.Td>
				<Menu position="bottom-end" shadow="md">
					<Menu.Target>
						<ActionIcon variant="subtle" aria-label="Ações">
							<IconDotsVertical size={18} />
						</ActionIcon>
					</Menu.Target>

					<Menu.Dropdown>
						<Menu.Item leftSection={<IconPencil size={16} />} onClick={() => handleEditClick(expense)} >
							Editar
						</Menu.Item>

						<Menu.Item
							color="red"
							leftSection={<IconTrash size={16} />}
							onClick={() => handleDeleteClick(expense)}
						>
							Excluir
						</Menu.Item>
					</Menu.Dropdown>
				</Menu>
			</Table.Td>
		</Table.Tr>
	))

	const invalidDateRange = Boolean(
		filters.dateFrom &&
		filters.dateTo &&
		filters.dateFrom > filters.dateTo
	)

	function handleApplyFilters() {
		setCurrentPage(0)
		setAppliedFilters({ ...filters })
	}

	function handleClearFilters() {
		setFilters({})
		setCurrentPage(0)
		setAppliedFilters({})
	}

	function handleExpenseCreated() {
		setCurrentPage(0)
		setRefreshKey((current) => current + 1)
	}

	function handleExpenseUpdated() {
		setRefreshKey((current) => current + 1)
	}

	function handleCreateClick() {
		setSelectedExpense(null)
		open()
	}

	function handleCloseModal() {
		setSelectedExpense(null)
		close()
	}

	function handleEditClick(expense: Expense) {
		setSelectedExpense(expense)
		open()
	}

	function handleDeleteClick(expense: Expense) {
		setExpenseToDelete(expense)
		openDelete()
	}

	function handleCloseDelete() {
		setExpenseToDelete(null)
		closeDelete()
	}

	function handleExpenseDeleted() {
		if (
			expensesPage?.content.length === 1 &&
			currentPage > 0
		) {
			setCurrentPage((current) => current - 1)
			return
		}

		setRefreshKey((current) => current + 1)
	}

	const hasAppliedFilters = Object.values(appliedFilters).some((value) => {
		if (Array.isArray(value)) {
			return value.length > 0
		}

		return value !== undefined && value !== null && value !== ''
	})

	return (
		<Stack gap="lg">
			<Group justify="space-between">
				<div>
					<Title>Despesas</Title>
					<Text c="dimmed" size="sm">
						Gerencie suas despesas e acompanhe seus gastos.
					</Text>
				</div>

				<Button leftSection={<IconPlus size={18} />} onClick={handleCreateClick}>
					Nova despesa
				</Button>
				<ExpenseFormModal
					opened={opened}
					onClose={handleCloseModal}
					onCreated={handleExpenseCreated}
					onUpdated={handleExpenseUpdated}
					expense={selectedExpense}
				/>
				<DeleteFormModal
					opened={deleteOpened}
					expense={expenseToDelete}
					onClose={handleCloseDelete}
					onDeleted={handleExpenseDeleted}
				/>
			</Group>
			<Paper withBorder p="md">
				<Stack gap="md">
					<SimpleGrid cols={{ base: 1, sm: 2, lg: 4 }}>
						<MultiFilter
							label="Categorias"
							placeholder="Todas as categorias"
							singular="categoria selecionada"
							plural="categorias selecionadas"
							options={categoryOptions}
							value={filters.categories}
							onChange={(categories) =>
								setFilters((current) => ({ ...current, categories }))
							}
						/>
						<MultiFilter
							label="Status"
							placeholder="Todos os status"
							singular="status selecionado"
							plural="status selecionados"
							options={statusOptions}
							value={filters.statuses}
							onChange={(statuses) =>
								setFilters((current) => ({ ...current, statuses }))
							}
						/>
						<DateInput
							label="Data inicial"
							placeholder="dd/mm/aaaa"
							value={filters.dateFrom ?? null}
							valueFormat="DD/MM/YYYY"
							clearable
							onChange={(value) =>
								setFilters((current) => ({ ...current, dateFrom: value ?? undefined }))
							}
						/>
						<DateInput
							label="Data final"
							placeholder="dd/mm/aaaa"
							value={filters.dateTo ?? null}
							valueFormat="DD/MM/YYYY"
							clearable
							error={invalidDateRange ? 'A data final deve ser posterior à inicial' : undefined}
							onChange={(value) =>
								setFilters((current) => ({ ...current, dateTo: value ?? undefined }))
							}
						/>
					</SimpleGrid>
					<Group justify="flex-end">
						<Button variant="default" onClick={handleClearFilters}>
							Limpar filtros
						</Button>
						<Button onClick={handleApplyFilters} disabled={invalidDateRange}>
							Aplicar filtros
						</Button>
					</Group>
				</Stack>
			</Paper>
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
								{hasAppliedFilters
									? 'Nenhuma despesa corresponde aos filtros selecionados.'
									: 'Cadastre sua primeira despesa para começar.'}
							</Text>
						</Stack>
					</Center>
				) : (
					<Stack gap="md">
						<Table.ScrollContainer minWidth={700}>
							<Table highlightOnHover verticalSpacing="xs">
								<Table.Thead>
									<Table.Tr>
										<Table.Th>Nome</Table.Th>
										<Table.Th>Categoria</Table.Th>
										<Table.Th>Data</Table.Th>
										<Table.Th>Status</Table.Th>
										<Table.Th>Valor</Table.Th>
										<Table.Th>Ações</Table.Th>
									</Table.Tr>
								</Table.Thead>

								<Table.Tbody>
									{rows}
								</Table.Tbody>
							</Table>
						</Table.ScrollContainer>
						{expensesPage && expensesPage.totalPages > 1 && (
							<Center pb="md">
								<Pagination
									total={expensesPage.totalPages}
									value={expensesPage.page + 1}
									onChange={(page) => setCurrentPage(page - 1)}
								/>
							</Center>
						)}
					</Stack>
				)}
			</Paper>
		</Stack>
	)

}

export default ExpensesPage
