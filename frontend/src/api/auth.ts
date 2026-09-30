const API_URL = import.meta.env.VITE_API_URL;


interface LoginRequest {
  username: string;
  password: string;
}

interface LoginResponse {
  token: string;
}

export interface User {
  id: number
  name: string
  email: string
}

export async function login(username: string, password: string): Promise<string> {
  const payload: LoginRequest = { username, password };

  const response = await fetch(`${API_URL}/auth/login`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(payload),
  });

  if (response.status === 401) {
    throw new Error('INVALID_CREDENTIALS');
  }

  if (response.status === 400) {
    throw new Error('INVALID_INPUT');
  }

  if (!response.ok) {
    throw new Error('SERVER_ERROR');
  }

  const data: LoginResponse = await response.json();
  return data.token;
}

export async function getCurrentUser(token: string): Promise<User> {
  const response = await fetch(`${API_URL}/users/me`, {
    method: "GET",
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  if (!response.ok) {
    throw new Error("INVALID_SESSION");
  }

  const data: User = await response.json();

  return data;
}
