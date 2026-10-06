import { Button, Group, Modal, NumberInput, Select, Stack, TextInput } from '@mantine/core'
import { DateInput } from '@mantine/dates'
import { useForm } from '@mantine/form'
import type { ExpenseCategory, ExpenseStatus } from '../types/expense'
import { categoryOptions, statusOptions } from '../constants/expenseFormatters'

interface ExpenseFormModalProps {
	opened: boolean
	onClose: () => void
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
}: ExpenseFormModalProps) {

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
		onClose()
	}

	return (
		<Modal
			opened={opened}
			onClose={handleClose}
			title="Nova despesa"
		>
			<form onSubmit={form.onSubmit((values) => {
				console.log(values)
			})}>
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
						<Button type="button" variant="default" onClick={handleClose}>
							Cancelar
						</Button>
						<Button type="submit">
							Cadastrar
						</Button>
					</Group>
				</Stack>
			</form>
		</Modal>
	)
}

export default ExpenseFormModal
