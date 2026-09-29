interface LoginRequest {
	username: string;
	password: string;
}

interface LoginResponse {
	token: string;
}

export async function login(username: string, password: string): Promise<string> {
  const payload: LoginRequest = { username, password };

  const response = await fetch("http://localhost:8080/auth/login", {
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
