const API_URL = import.meta.env.VITE_API_URL

async function request<T>(path: string, options: RequestInit = {}, token?: string): Promise<T> {
	const response = await fetch(`${API_URL}${path}`, {
		...options,
		headers: {
			'Content-Type': 'application/json',
			...(token && { Authorization: `Bearer ${token}` }),
			...options.headers,
		}
	})

	if (!response.ok) {
		throw new Error(`Erro ${response.status}: ${response.statusText}`)
	}

	if (response.status === 204) {
		return undefined as T
	}

	return response.json() as Promise<T>
}

export const http = {
	get: <T>(path: string, token?: string) => request<T>(path, {}, token),

	post: <T>(path: string, body: unknown, token?: string) =>
		request<T>(path, { method: 'POST', body: JSON.stringify(body) }, token),

	patch: <T>(path: string, body: unknown, token?: string) =>
		request<T>(path, { method: 'PATCH', body: JSON.stringify(body) }, token),

	delete: <T = void>(path: string, token?: string) => request<T>(path, { method: 'DELETE' }, token)
}
