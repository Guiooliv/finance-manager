import { Anchor, Button, Paper, PasswordInput, TextInput, Container, Group } from '@mantine/core'
import classes from './LoginPage.module.css'

function LoginPage() {
	return (
		<Container size={420} my={40}>
			<h1 className={classes.title}>
				Welcome back!
			</h1>

			<Paper withBorder shadow="sm" p={22} mt={30} radius="md">
				<TextInput label="Username" placeholder="user" required radius="md" />
				<PasswordInput label="Password" placeholder="Your password" required mt="md" radius="md" />
				<Button fullWidth mt="xl" radius="md">
					Sign in
				</Button>
				<Group justify="space-between" mt="lg">
					<Anchor className={classes.anchor}>
						Forgot password?
					</Anchor>
				</Group>
			</Paper>
		</Container>
	);
}

export default LoginPage
