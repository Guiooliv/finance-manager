import { AppShell, Avatar, Group, NavLink, ScrollArea, Text } from "@mantine/core"
import { IconLayoutDashboard, IconReceipt, } from '@tabler/icons-react'
import classes from './AppLayout.module.css'
import { Link, Outlet, useLocation } from 'react-router-dom'

function AppLayout() {
	const location = useLocation()
	return (
		<AppShell navbar={{ width: 250, breakpoint: 'sm', }} padding="md">

			<AppShell.Navbar className={classes.navbar}>

				<AppShell.Section className={classes.header}>
					<Text fw={700} size="lg">
						Finance Manager
					</Text>
				</AppShell.Section>

				<AppShell.Section grow component={ScrollArea} className={classes.navigation}>
					<NavLink
						component={Link}
						to="/dashboard"
						label="Dashboard"
						leftSection={<IconLayoutDashboard size={18} />}
						className={classes.navLink}
						active={location.pathname === '/dashboard'}
					/>
					<NavLink
						component={Link}
						to="/expenses"
						label="Despesas"
						leftSection={<IconReceipt size={18} />}
						className={classes.navLink}
						active={location.pathname === '/expenses'}
					/>
				</AppShell.Section>

				<AppShell.Section className={classes.user}>
					<Group gap='sm'>
						<Avatar size={36} radius="xl">
							G
						</Avatar>

						<div>
							<Text size="sm" fw={500}>
								Guilherme
							</Text>

							<Text size="xs" c="dimmed">
								usuario1
							</Text>
						</div>
					</Group>
				</AppShell.Section>

			</AppShell.Navbar>

			<AppShell.Main>
				<Outlet />
			</AppShell.Main>
		</AppShell>
	)

}

export default AppLayout
