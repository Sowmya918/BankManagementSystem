import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../services/api'

const INITIAL_FORM = {
  username: '',
  password: '',
  role: 'CUSTOMER',
}

const ROLES = ['CUSTOMER', 'ADMIN', 'EMPLOYEE']

function Login() {
  const navigate = useNavigate()

  const [form, setForm] = useState(INITIAL_FORM)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const handleChange = ({ target }) => {
    const { name, value } = target

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }))

    if (error) {
      setError('')
    }
  }

  const handleSubmit = async (event) => {
    event.preventDefault()

    if (loading) {
      return
    }

    setError('')
    setLoading(true)

    try {
      const response = await api.users.signin({
        username: form.username.trim(),
        password: form.password,
        role: form.role,
      })

      if (!response?.token) {
        throw new Error('Authentication failed. No token received.')
      }

      localStorage.setItem('token', response.token)

      localStorage.setItem(
          'user',
          JSON.stringify({
            id: response.id,
            username: response.username,
            role: response.role,
            status: response.status,
          }),
      )

      navigate('/', { replace: true })
    } catch (err) {
      console.error('Login failed:', err)

      setError(
          err?.message ||
          'Unable to sign in. Please check your credentials and try again.',
      )
    } finally {
      setLoading(false)
    }
  }

  return (
      <main className="login-page">
        <div className="login-card">
          <h1>Bank Login</h1>
          <p>Sign in to your account</p>

          {error && (
              <div
                  className="alert error"
                  role="alert"
                  aria-live="polite"
              >
                {error}
              </div>
          )}

          <form onSubmit={handleSubmit} noValidate>
            <div className="form-group">
              <label htmlFor="username">Username</label>

              <input
                  id="username"
                  name="username"
                  type="text"
                  value={form.username}
                  onChange={handleChange}
                  placeholder="Enter username"
                  autoComplete="username"
                  autoFocus
                  disabled={loading}
                  required
              />
            </div>

            <div className="form-group">
              <label htmlFor="password">Password</label>

              <input
                  id="password"
                  name="password"
                  type="password"
                  value={form.password}
                  onChange={handleChange}
                  placeholder="Enter password"
                  autoComplete="current-password"
                  disabled={loading}
                  required
              />
            </div>

            <div className="form-group">
              <label htmlFor="role">Role</label>

              <select
                  id="role"
                  name="role"
                  value={form.role}
                  onChange={handleChange}
                  disabled={loading}
                  required
              >
                {ROLES.map((role) => (
                    <option key={role} value={role}>
                      {role}
                    </option>
                ))}
              </select>
            </div>

            <button
                type="submit"
                className="login-button"
                disabled={
                    loading ||
                    !form.username.trim() ||
                    !form.password
                }
            >
              {loading ? 'Signing in...' : 'Login'}
            </button>
          </form>
        </div>
      </main>
  )
}

export default Login
