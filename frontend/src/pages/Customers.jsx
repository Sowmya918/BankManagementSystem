import { useCallback, useEffect, useState } from 'react'
import { api } from '../services/api'

const EMPTY_FORM = {
    username: '',
    name: '',
    email: '',
    mobileNumber: '',
    dateOfBirth: '',
    address: '',
    city: '',
    state: '',
    pincode: '',
}

const FIELDS = [
    { name: 'username', label: 'Username', type: 'text' },
    { name: 'name', label: 'Full Name', type: 'text' },
    { name: 'email', label: 'Email', type: 'email' },
    { name: 'mobileNumber', label: 'Mobile Number', type: 'tel' },
    { name: 'dateOfBirth', label: 'Date of Birth', type: 'date' },
    { name: 'address', label: 'Address', type: 'text' },
    { name: 'city', label: 'City', type: 'text' },
    { name: 'state', label: 'State', type: 'text' },
    { name: 'pincode', label: 'Pincode', type: 'text' },
]

function Customers() {
    const [rows, setRows] = useState([])
    const [form, setForm] = useState(EMPTY_FORM)
    const [editing, setEditing] = useState(null)
    const [loading, setLoading] = useState(true)
    const [saving, setSaving] = useState(false)
    const [deleting, setDeleting] = useState(null)
    const [error, setError] = useState('')
    const [success, setSuccess] = useState('')

    const loadCustomers = useCallback(async () => {
        try {
            setLoading(true)
            setError('')

            const data = await api.customers.all()

            setRows(Array.isArray(data) ? data : [])
        } catch (err) {
            console.error('Failed to load customers:', err)
            setError(err?.message || 'Failed to load customers.')
        } finally {
            setLoading(false)
        }
    }, [])

    useEffect(() => {
        loadCustomers()
    }, [loadCustomers])

    const handleChange = ({ target }) => {
        const { name, value } = target

        setForm((previous) => ({
            ...previous,
            [name]: value,
        }))

        setError('')
        setSuccess('')
    }

    const resetForm = () => {
        setForm({ ...EMPTY_FORM })
        setEditing(null)
    }

    const handleSubmit = async (event) => {
        event.preventDefault()

        if (saving) {
            return
        }

        setError('')
        setSuccess('')
        setSaving(true)

        try {
            const payload = {
                ...form,
                username: form.username.trim(),
                name: form.name.trim(),
                email: form.email.trim(),
                mobileNumber: form.mobileNumber.trim(),
                address: form.address.trim(),
                city: form.city.trim(),
                state: form.state.trim(),
                pincode: form.pincode.trim(),
            }

            if (editing !== null) {
                await api.customers.update(editing, payload)
                setSuccess('Customer updated successfully.')
            } else {
                await api.customers.create(payload)
                setSuccess('Customer created successfully.')
            }

            resetForm()
            await loadCustomers()
        } catch (err) {
            console.error('Customer operation failed:', err)
            setError(err?.message || 'Customer operation failed.')
        } finally {
            setSaving(false)
        }
    }

    const handleEdit = (customer) => {
        setEditing(customer.id)

        setForm({
            ...EMPTY_FORM,
            ...customer,
            username: customer.username || '',
            name: customer.name || '',
            email: customer.email || '',
            mobileNumber: customer.mobileNumber || '',
            dateOfBirth: customer.dateOfBirth || '',
            address: customer.address || '',
            city: customer.city || '',
            state: customer.state || '',
            pincode: customer.pincode || '',
        })

        setError('')
        setSuccess('')
    }

    const handleCancel = () => {
        resetForm()
        setError('')
        setSuccess('')
    }

    const handleDelete = async (id) => {
        if (deleting !== null) {
            return
        }

        const confirmed = window.confirm(
            'Are you sure you want to delete this customer?',
        )

        if (!confirmed) {
            return
        }

        try {
            setDeleting(id)
            setError('')
            setSuccess('')

            await api.customers.remove(id)

            setSuccess('Customer deleted successfully.')

            if (editing === id) {
                resetForm()
            }

            await loadCustomers()
        } catch (err) {
            console.error('Failed to delete customer:', err)
            setError(err?.message || 'Failed to delete customer.')
        } finally {
            setDeleting(null)
        }
    }

    return (
        <div className="page">
            <div className="page-head">
                <div>
                    <h1>Customers</h1>
                    <p>Create and manage customer records.</p>
                </div>
            </div>

            {error && (
                <div className="alert error" role="alert" aria-live="polite">
                    {error}
                </div>
            )}

            {success && (
                <div className="alert success" role="status" aria-live="polite">
                    {success}
                </div>
            )}

            <div className="grid-2">
                <section className="panel">
                    <h2>{editing !== null ? 'Edit Customer' : 'Add Customer'}</h2>

                    <form className="form-grid" onSubmit={handleSubmit}>
                        {FIELDS.map((field) => (
                            <label key={field.name} htmlFor={`customer-${field.name}`}>
                                {field.label}

                                <input
                                    id={`customer-${field.name}`}
                                    type={field.type}
                                    name={field.name}
                                    value={form[field.name]}
                                    onChange={handleChange}
                                    placeholder={`Enter ${field.label.toLowerCase()}`}
                                    disabled={saving}
                                    required
                                />
                            </label>
                        ))}

                        <div className="form-actions">
                            <button
                                type="submit"
                                className="primary"
                                disabled={saving}
                            >
                                {saving
                                    ? 'Saving...'
                                    : editing !== null
                                        ? 'Update Customer'
                                        : 'Create Customer'}
                            </button>

                            {editing !== null && (
                                <button
                                    type="button"
                                    onClick={handleCancel}
                                    disabled={saving}
                                >
                                    Cancel
                                </button>
                            )}
                        </div>
                    </form>
                </section>

                <section className="panel">
                    <div className="panel-header">
                        <div>
                            <h2>Customer List</h2>
                            <p>
                                {rows.length} customer{rows.length !== 1 ? 's' : ''}
                            </p>
                        </div>

                        <button
                            type="button"
                            onClick={loadCustomers}
                            disabled={loading}
                        >
                            {loading ? 'Loading...' : 'Refresh'}
                        </button>
                    </div>

                    <div className="table-wrap">
                        {loading ? (
                            <p>Loading customers...</p>
                        ) : rows.length === 0 ? (
                            <p>No customers found.</p>
                        ) : (
                            <table>
                                <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Name</th>
                                    <th>Email</th>
                                    <th>Mobile</th>
                                    <th>City</th>
                                    <th>Actions</th>
                                </tr>
                                </thead>

                                <tbody>
                                {rows.map((customer) => (
                                    <tr key={customer.id}>
                                        <td>{customer.id}</td>
                                        <td>{customer.name}</td>
                                        <td>{customer.email}</td>
                                        <td>{customer.mobileNumber}</td>
                                        <td>{customer.city}</td>

                                        <td>
                                            <button
                                                type="button"
                                                className="link-btn"
                                                onClick={() => handleEdit(customer)}
                                                disabled={deleting !== null}
                                            >
                                                Edit
                                            </button>

                                            <button
                                                type="button"
                                                className="danger-link"
                                                onClick={() => handleDelete(customer.id)}
                                                disabled={deleting !== null}
                                            >
                                                {deleting === customer.id
                                                    ? 'Deleting...'
                                                    : 'Delete'}
                                            </button>
                                        </td>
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

export default Customers
