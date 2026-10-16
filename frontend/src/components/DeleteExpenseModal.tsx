import { Alert, Button, Group, Modal, Stack, Text } from '@mantine/core'
import { useState } from 'react'
import type { Expense } from '../types/expense'

import { useAuth } from '../auth/AuthContext'
import { expenseApi } from '../api/expenses'

interface DeleteFormModalProps {
	opened: boolean
	expense: Expense | null
	onClose: () => void
	onDeleted: () => void
}

function DeleteFormModal({
	opened,
	expense,
	onClose,
	onDeleted
}: DeleteFormModalProps) {

	const { token } = useAuth()

	const [deleting, setDeleting] = useState(false)
	const [deleteError, setDeleteError] = useState<string | null>(null)

	async function handleDelete() {
		if (!token || !expense || deleting) {
			return
		}

		setDeleting(true)
		setDeleteError(null)

		try {
			await expenseApi.remove(expense.id, token)

			onClose()
			onDeleted()
		} catch (err) {
			console.error(err)
			setDeleteError('Não foi possível excluir a despesa.')
		} finally {
			setDeleting(false)
		}
	}

	function handleClose() {
		setDeleteError(null)
		onClose()
	}

	return (
		<Modal
			opened={opened}
			onClose={handleClose}
			title="Excluir despesa"
			closeOnEscape={!deleting}
			closeOnClickOutside={!deleting}
			withCloseButton={!deleting}
		>
			<Stack>
				<Text>
					Tem certeza de que deseja excluir
					{' '}
					<strong>{expense?.name}</strong>?
				</Text>

				<Text size="sm" c="dimmed">
					Esta ação não poderá ser desfeita.
				</Text>

				{deleteError && (
					<Alert color="red">
						{deleteError}
					</Alert>
				)}

				<Group justify="flex-end">
					<Button
						variant="default"
						onClick={handleClose}
						disabled={deleting}
					>
						Cancelar
					</Button>

					<Button
						color="red"
						onClick={handleDelete}
						loading={deleting}
					>
						Excluir
					</Button>
				</Group>
			</Stack>
		</Modal>
	)
}

export default DeleteFormModal
