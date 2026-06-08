const BASE_URL = '/api'

interface Result<T> {
  code: number
  data: T
  message: string
}

function getToken(): string | null {
  return localStorage.getItem('token')
}

let handling401 = false

export async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json;charset=UTF-8',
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
    if (!handling401) {
      handling401 = true
      const [{ useAuthStore }, { showToast }, router] = await Promise.all([
        import('../stores/auth'),
        import('vant'),
        import('../router')
      ])

      useAuthStore().logout()

      showToast('登录已过期，请重新登录')

      const currentPath = router.default.currentRoute.value.fullPath
      router.default.replace({ name: 'Login', query: { redirect: currentPath } })
    }
    throw new Error('登录已过期，请重新登录')
  }

  if (res.status === 403) {
    const { showToast } = await import('vant')
    showToast('无权限访问该资源')
    throw new Error('无权限访问')
  }

  const json: Result<T> = await res.json()

  if (json.code !== 200) {
    throw new Error(json.message || '请求失败')
  }

  return json.data
}
