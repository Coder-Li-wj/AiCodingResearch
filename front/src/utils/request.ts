const BASE_URL = '/api'

interface Result<T> {
  code: number
  data: T
  message: string
}

function getToken(): string | null {
  return localStorage.getItem('token')
}

export async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...((options?.headers as Record<string, string>) || {})
  }

  const token = getToken()
  if (token) {
    headers['Authorization'] = `Bearer ${token}`
  }

  const res = await fetch(`${BASE_URL}${url}`, {
    ...options,
    headers
  })

  if (res.status === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    window.location.href = '/login'
    throw new Error('未授权，请重新登录')
  }

  const json: Result<T> = await res.json()

  if (json.code !== 200) {
    throw new Error(json.message || '请求失败')
  }

  return json.data
}
