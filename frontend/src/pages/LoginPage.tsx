import { Button, Paper, PasswordInput, TextInput, Container, Text } from '@mantine/core'
import { useState } from "react";
import { login } from '../api/auth.ts'
import classes from './LoginPage.module.css'

function LoginPage() {
	const [username, setUsername] = useState('');
	const [password, setPassword] = useState('');
	const [error, setError] = useState('');
	const [loading, setLoading] = useState(false);

	async function handleLogin() {
		setError('');

		if (!username.trim() || !password.trim()) {
			setError('Preencha o usuário e a senha.');
			return;
		}

		setLoading(true);

		try {
			const token = await login(username, password);
			console.log('Login realizado:', Boolean(token));

		} catch (err) {
			if (err instanceof Error) {
				switch (err.message) {
					case 'INVALID_CREDENTIALS':
						setError('Usuário ou senha incorretos.');
						break;
					case 'INVALID_INPUT':
						setError('Verifique os dados informados.');
						break;
					default:
						setError('Não foi possível realizar o login. Tente novamente mais tarde.');
				}
			} else {
				setError('Não foi possível realizar o login.');
			}
		} finally {
			setLoading(false);
		}
	}

	return (
		<Container size={500} className={classes.container}>
			<h1 className={classes.title}>Welcome back!</h1>

			<Paper className={classes.paper}>
				<TextInput label="Username" placeholder="User" required className={classes.inputs}
					value={username} onChange={(e) => setUsername(e.target.value)} />

				<PasswordInput label="Password" placeholder="Password" required className={classes.inputs}
					value={password} onChange={(e) => setPassword(e.target.value)} />

				{error && <Text c="red" size="10px" mt="sm">{error}</Text>}

				<Button type="button" loading={loading} className={classes.button} onClick={handleLogin}>Sign in</Button>
			</Paper>
		</Container>
	);
}

export default LoginPage
