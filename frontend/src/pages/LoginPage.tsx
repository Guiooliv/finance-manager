import { Button, Paper, PasswordInput, TextInput, Container } from '@mantine/core'
import classes from './LoginPage.module.css'

function LoginPage() {
	return (
		<Container size={500} className={classes.container}>
			<h1 className={classes.title}>Welcome back!</h1>
			<Paper className={classes.paper}>
				<TextInput label="Username" placeholder="User" required className={classes.inputs} />
				<PasswordInput label="Password" placeholder="Password" required className={classes.inputs} />
				<Button className={classes.button}>Sign in</Button>
			</Paper>
		</Container>
	);
}

export default LoginPage
