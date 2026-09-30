import { createContext, useContext } from 'react'
import type { User } from '../api/auth'

interface AuthContextData {
    user: User | null;
    token: string | null;
    loading: boolean;
    isAuthenticated: boolean;

    signIn(username: string, password: string): Promise<void>;
    logout(): void;
}

export const AuthContext = createContext<AuthContextData | undefined>(
    undefined
)

export function useAuth() {
    const context = useContext(AuthContext);

    if (context === undefined) {
        throw new Error('useAuth deve ser utilizado dentro de AuthProvider');
    }

    return context
}
