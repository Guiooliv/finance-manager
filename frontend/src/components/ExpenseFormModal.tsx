import { Button, Group, Modal, NumberInput, Select, Stack, TextInput, Alert } from '@mantine/core'
import { DateInput } from '@mantine/dates'
import { useForm } from '@mantine/form'
import type { ExpenseCategory, ExpenseStatus, ExpenseCreateRequest } from '../types/expense'
import { categoryOptions, statusOptions } from '../constants/expenseFormatters'
import { useState } from 'react'
import { useAuth } from '../auth/AuthContext'
import { expenseApi } from '../api/expenses'

interface ExpenseFormModalProps {
	opened: boolean
	onClose: () => void
	onCreated: () => void
}

type ExpenseFormValues = {
	name: string
	amount: number | ''
	date: string | null
	category: ExpenseCategory | null
	status: ExpenseStatus | null
}

function ExpenseFormModal({
	opened,
	onClose,
	onCreated
}: ExpenseFormModalProps) {

	const { token } = useAuth()

	const [submitting, setSubmitting] = useState(false)
	const [submitError, setSubmitError] = useState<string | null>(null)

	const form = useForm<ExpenseFormValues>({
		initialValues: {
			name: '',
			amount: '',
			date: null,
			category: null,
			status: null
		},
		validate: {
			name: (value) => {
				if (!value.trim()) {
					return 'Informe o nome da despesa'
				}

				if (value.trim().length > 100) {
					return 'O nome deve ter no máximo 100 caracteres'
				}

				return null
			},

			amount: (value) => {
				if (value === '') {
					return 'Informe o valor'
				}

				if (value <= 0) {
					return 'O valor deve ser maior que zero'
				}

				return null
			},

			date: (value) =>
				value ? null : 'Informe a data',

			category: (value) =>
				value ? null : 'Selecione uma categoria',

			status: (value) =>
				value ? null : 'Selecione um status'
		}
	})

	function handleClose() {
		form.reset()
		setSubmitError(null)
		onClose()
	}

	async function handleSubmit(values: ExpenseFormValues) {
		if (
			!token ||
			values.amount === '' ||
			!values.date ||
			!values.category ||
			!values.status
		) {
			return
		}

		const request: ExpenseCreateRequest = {
			name: values.name.trim(),
			amount: values.amount,
			date: values.date,
			category: values.category,
			status: values.status
		}

		setSubmitting(true)
		setSubmitError(null)

		try {
			await expenseApi.create(request, token)

			form.reset()
			onClose()
			onCreated()
		} catch (err) {
			console.error(err)
			setSubmitError('Não foi possível cadastrar a despesa.')
		} finally {
			setSubmitting(false)
		}
	}

	return (
		<Modal
			opened={opened}
			onClose={handleClose}
			title="Nova despesa"
		>
			<form onSubmit={form.onSubmit(handleSubmit)}>
				<Stack>
					<TextInput
						label="Nome"
						placeholder="Ex: Supermercado"
						withAsterisk
						{...form.getInputProps('name')}
					/>
					<NumberInput
						label="Valor"
						placeholder="0,00"
						prefix="R$ "
						decimalScale={2}
						min={0}
						withAsterisk
						{...form.getInputProps('amount')}
					/>
					<DateInput
						label="Data"
						placeholder="dd/mm/aaaa"
						valueFormat="DD/MM/YYYY"
						clearable
						withAsterisk
						{...form.getInputProps('date')}
					/>
					<Select
						label="Categoria"
						placeholder="Selecione uma categoria"
						data={categoryOptions}
						withAsterisk
						{...form.getInputProps('category')}
					/>
					<Select
						label="Status"
						placeholder="Selecione um status"
						data={statusOptions}
						withAsterisk
						{...form.getInputProps('status')}
					/>
					<Group justify="flex-end">
						{submitError && (
							<Alert color="red">
								{submitError}
							</Alert>
						)}
						<Button type="button" variant="default" onClick={handleClose}>
							Cancelar
						</Button>
						<Button type="submit" loading={submitting}>
							Cadastrar
						</Button>
					</Group>
				</Stack>
			</form>
		</Modal>
	)
}

export default ExpenseFormModal
