const base = import.meta.env.VITE_AUTH_API_URL || '/auth-api'
async function request(path, body) { const response = await fetch(`${base}${path}`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) }); if (!response.ok) { const error = await response.json().catch(() => ({})); throw new Error(error.message || 'Authentication failed.'); } return response.json() }
export const authApi = { login: body => request('/auth/login', body), register: body => request('/auth/register', body) }
