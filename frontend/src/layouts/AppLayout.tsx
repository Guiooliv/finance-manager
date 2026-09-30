import { AppShell, Avatar, Group, NavLink, ScrollArea, Text } from "@mantine/core"
import { IconLayoutDashboard, IconReceipt, } from '@tabler/icons-react'
import { Link, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

import classes from './AppLayout.module.css'

function AppLayout() {

	const location = useLocation()
	const { user } = useAuth()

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
							{user?.name.charAt(0).toUpperCase()}
						</Avatar>

						<div>
							<Text size="sm" fw={500}>
								{user?.name}
							</Text>

							<Text size="xs" c="dimmed">
								{user?.email}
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
