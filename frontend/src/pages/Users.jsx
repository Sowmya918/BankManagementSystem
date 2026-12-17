import { useEffect, useState } from 'react'
import { api } from '../services/api'

const initialForm = {
    username: '',
    password: '',
    role: 'CUSTOMER',
}

export default function Users() {
    const [rows, setRows] = useState([])
    const [form, setForm] = useState(initialForm)
    const [loading, setLoading] = useState(true)
    const [saving, setSaving] = useState(false)
    const [error, setError] = useState('')
    const [success, setSuccess] = useState('')

    const loadUsers = async () => {
        try {
            setLoading(true)
            setError('')

            const data = await api.users.all()

            setRows(Array.isArray(data) ? data : [])
        } catch (err) {
            console.error('Failed to load users:', err)
            setError(err.message || 'Failed to load users.')
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        loadUsers()
    }, [])

    const handleChange = (event) => {
        const { name, value } = event.target

        setForm((previous) => ({
            ...previous,
            [name]: value,
        }))
    }

    const handleSubmit = async (event) => {
        event.preventDefault()

        setError('')
        setSuccess('')
        setSaving(true)

        try {
            await api.users.signup(form)

            setForm(initialForm)
            setSuccess('User created successfully.')

            await loadUsers()
        } catch (err) {
            console.error('Failed to create user:', err)
            setError(err.message || 'Failed to create user.')
        } finally {
            setSaving(false)
        }
    }

    return (
        <div className="page">

            <div className="page-head">
                <div>
                    <h1>Users</h1>
                    <p>Create and manage application users.</p>
                </div>
            </div>

            {error && (
                <div className="alert error">
                    {error}
                </div>
            )}

            {success && (
                <div className="alert success">
                    {success}
                </div>
            )}

            <div className="grid-2">

                {/* Create User */}
                <section className="panel">
                    <h2>Create User</h2>

                    <form onSubmit={handleSubmit}>

                        <label>
                            Username

                            <input
                                type="text"
                                name="username"
                                value={form.username}
                                onChange={handleChange}
                                placeholder="Enter username"
                                required
                            />
                        </label>

                        <label>
                            Password

                            <input
                                type="password"
                                name="password"
                                value={form.password}
                                onChange={handleChange}
                                placeholder="Enter password"
                                required
                            />
                        </label>

                        <label>
                            Role

                            <select
                                name="role"
                                value={form.role}
                                onChange={handleChange}
                            >
                                <option value="CUSTOMER">CUSTOMER</option>
                                <option value="ADMIN">ADMIN</option>
                                <option value="EMPLOYEE">EMPLOYEE</option>
                            </select>
                        </label>

                        <button
                            type="submit"
                            className="primary"
                            disabled={saving}
                        >
                            {saving ? 'Creating...' : 'Create User'}
                        </button>

                    </form>
                </section>

                {/* User List */}
                <section className="panel">
                    <div className="panel-header">
                        <div>
                            <h2>User List</h2>
                            <p>{rows.length} user(s)</p>
                        </div>

                        <button
                            type="button"
                            onClick={loadUsers}
                            disabled={loading}
                        >
                            {loading ? 'Loading...' : 'Refresh'}
                        </button>
                    </div>

                    <div className="table-wrap">

                        {loading ? (
                            <p>Loading users...</p>
                        ) : rows.length === 0 ? (
                            <p>No users found.</p>
                        ) : (
                            <table>

                                <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Username</th>
                                    <th>Role</th>
                                    <th>Status</th>
                                </tr>
                                </thead>

                                <tbody>
                                {rows.map((user) => (
                                    <tr key={user.id}>
                                        <td>{user.id}</td>
                                        <td>{user.username}</td>
                                        <td>{user.role}</td>
                                        <td>{user.status}</td>
                                    </tr>
                                ))}
                                </tbody>

                            </table>
                        )}

                    </div>
                </section>

            </div>

        </div>
    )
}
