import { useEffect, useState, type ReactNode } from 'react'

import { getCurrentUser, login, type User } from '../api/auth'
import { AuthContext } from './AuthContext'

interface AuthProviderProps {
	children: ReactNode;
}

function AuthProvider({ children }: AuthProviderProps) {
	const [token, setToken] = useState<string | null>(null);
	const [user, setUser] = useState<User | null>(null);
	const [loading, setLoading] = useState(true);

	const isAuthenticated = token !== null && user !== null;

	useEffect(() => {
		async function restoreSession() {
			const storedToken = sessionStorage.getItem('finance-manager-token')

			if (!storedToken) {
				setLoading(false)
				return;
			}

			try {
				const currentUser = await getCurrentUser(storedToken);

				setToken(storedToken)
				setUser(currentUser)
			} catch {
				sessionStorage.removeItem('finance-manager-token')
			} finally {
				setLoading(false)
			}
		}


		restoreSession();
	}, []);

	async function signIn(username: string, password: string) {
		const receivedToken = await login(username, password);

		const currentUser = await getCurrentUser(receivedToken);

		sessionStorage.setItem('finance-manager-token', receivedToken);

		setToken(receivedToken);
		setUser(currentUser);

	}

	function logout() {
		sessionStorage.removeItem('finance-manager-token');

		setToken(null);
		setUser(null);
	}

	return (
		<AuthContext.Provider
			value={{
				user,
				token,
				loading,
				isAuthenticated,
				signIn,
				logout,
			}}
		>
			{children}
		</AuthContext.Provider>
	);
}

export default AuthProvider;
