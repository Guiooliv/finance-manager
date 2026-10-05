import { AppShell, Avatar, Group, NavLink, ScrollArea, Text, ActionIcon } from "@mantine/core"
import { IconLayoutDashboard, IconReceipt, IconLogout } from '@tabler/icons-react'
import { Link, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

import classes from './AppLayout.module.css'

function AppLayout() {

	const location = useLocation()
	const { user, logout } = useAuth()
	const navigate = useNavigate()

	function handleLogout() {
		logout()
		navigate('/login', { replace: true })
	}

	return (
		<AppShell navbar={{ width: 250, breakpoint: 'sm', }} padding="md">
			<AppShell.Navbar className={classes.navbar}>
				<AppShell.Section className={classes.header}>
					<Text fw={700} size="lg">
						Finance <span style={{
							color: "var(--fm-secondary)",
							fontWeight: "700"
						}}>Manager</span>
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
					<Group justify="space-between" wrap="nowrap">

						<Group gap="sm" wrap="nowrap">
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

						<ActionIcon
							variant="subtle"
							aria-label="Sair"
							onClick={handleLogout}
						>
							<IconLogout size={18} />
						</ActionIcon>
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
