import { AppShell, NavLink, Text, ScrollArea } from "@mantine/core"

function AppLayout() {
	return (
		<AppShell navbar={{ width: 250, breakpoint: 'sm', }} padding="md">
			<AppShell.Navbar p="md">
				<AppShell.Section>
					<Text fw={700} size="lg" mb="md">
						Finance Manager
					</Text>
				</AppShell.Section >
				<AppShell.Section grow component={ScrollArea}>
					<NavLink label="Dashboard" />
					<NavLink label="Despesas" />
				</AppShell.Section>
				<AppShell.Section>
					<p>usuario1@</p>
				</AppShell.Section>
			</AppShell.Navbar>
			<AppShell.Main>
				<Text>Conteúdo da aplicação</Text>
			</AppShell.Main>
		</AppShell>
	)

}

export default AppLayout
