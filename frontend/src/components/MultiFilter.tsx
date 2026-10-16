import { Button, Checkbox, Input, Popover, Stack } from '@mantine/core'
import { IconChevronDown } from '@tabler/icons-react'

export type MultiFilterOption<T extends string> = {
	value: T
	label: string
}

type MultiFilterProps<T extends string> = {
	label: string
	placeholder: string
	singular: string
	plural: string
	options: MultiFilterOption<T>[]
	value: T[] | undefined
	onChange: (values: T[] | undefined) => void
}

export function MultiFilter<T extends string>({
	label,
	placeholder,
	singular,
	plural,
	options,
	value,
	onChange
}: MultiFilterProps<T>) {
	const count = value?.length ?? 0

	return (
		<Input.Wrapper label={label}>
			<Popover width="target" position="bottom-start" shadow="md">
				<Popover.Target>
					<Button
						variant="default"
						fullWidth
						justify="space-between"
						rightSection={<IconChevronDown size={16} />}
						fw={400}
					>
						{count === 0 ? placeholder : `${count} ${count === 1 ? singular : plural}`}
					</Button>
				</Popover.Target>

				<Popover.Dropdown>
					<Checkbox.Group
						value={value ?? []}
						onChange={(values) =>
							onChange(values.length ? (values as T[]) : undefined)
						}
					>
						<Stack gap="xs">
							{options.map((option) => (
								<Checkbox
									key={option.value}
									value={option.value}
									label={option.label}
								/>
							))}
						</Stack>
					</Checkbox.Group>
				</Popover.Dropdown>
			</Popover>
		</Input.Wrapper>
	)
}
