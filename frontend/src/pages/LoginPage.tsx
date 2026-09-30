import { Button, Paper, PasswordInput, TextInput, Container, Text } from '@mantine/core'
import { useState, type SubmitEvent } from 'react'
import { useAuth } from '../auth/AuthContext'
import { useNavigate, Navigate } from 'react-router-dom'

import classes from './LoginPage.module.css'

function LoginPage() {
	const [username, setUsername] = useState('');
	const [password, setPassword] = useState('');
	const [error, setError] = useState('');
	const [isSubmitting, setIsSubmitting] = useState(false);

	const { signIn, isAuthenticated, loading } = useAuth();
	const navigate = useNavigate();

	if (loading) {
		return null;
	}

	if (isAuthenticated) {
		return <Navigate to="/dashboard" replace />;
	}

	async function handleLogin(event: SubmitEvent<HTMLFormElement>) {
		event.preventDefault();
		setError('');

		if (!username.trim() || !password.trim()) {
			setError('Preencha o usuário e a senha.');
			return;
		}

		setIsSubmitting(true);

		try {
			await signIn(username, password);

			navigate('/dashboard', { replace: true });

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
			setIsSubmitting(false);
		}
	}

	return (
		<Container size={500} className={classes.container}>
			<h1 className={classes.title}>Welcome back!</h1>

			<Paper component="form" onSubmit={handleLogin} className={classes.paper}>
				<TextInput label="Username" placeholder="User" required className={classes.inputs}
					value={username} onChange={(e) => setUsername(e.target.value)} />

				<PasswordInput label="Password" placeholder="Password" required className={classes.inputs}
					value={password} onChange={(e) => setPassword(e.target.value)} />

				{error && <Text c="red" size="10px" mt="sm">{error}</Text>}

				<Button type="submit" loading={isSubmitting} className={classes.button}>Sign in</Button>
			</Paper>
		</Container>
	);
}

export default LoginPage
