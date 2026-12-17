import { useCallback, useEffect, useState } from 'react'
import { api } from '../services/api'

const INITIAL_FORM = {
    accountType: 'SAVINGS',
    balance: '',
    customerId: '',
}

const ACCOUNT_TYPES = ['SAVINGS', 'CURRENT']

function Accounts() {
    const [rows, setRows] = useState([])
    const [customers, setCustomers] = useState([])
    const [form, setForm] = useState({ ...INITIAL_FORM })

    const [loading, setLoading] = useState(true)
    const [loadingCustomers, setLoadingCustomers] = useState(true)
    const [saving, setSaving] = useState(false)

    const [error, setError] = useState('')
    const [success, setSuccess] = useState('')

    const loadAccounts = useCallback(async () => {
        try {
            setLoading(true)
            setError('')

            const data = await api.accounts.all()

            setRows(Array.isArray(data) ? data : [])
        } catch (err) {
            console.error('Failed to load accounts:', err)
            setError(err?.message || 'Failed to load accounts.')
        } finally {
            setLoading(false)
        }
    }, [])

    const loadCustomers = useCallback(async () => {
        try {
            setLoadingCustomers(true)

            const data = await api.customers.all()

            setCustomers(Array.isArray(data) ? data : [])
        } catch (err) {
            console.error('Failed to load customers:', err)
            setError(err?.message || 'Failed to load customers.')
        } finally {
            setLoadingCustomers(false)
        }
    }, [])

    useEffect(() => {
        loadAccounts()
        loadCustomers()
    }, [loadAccounts, loadCustomers])

    const handleChange = ({ target }) => {
        const { name, value } = target

        setForm((previous) => ({
            ...previous,
            [name]: value,
        }))

        setError('')
        setSuccess('')
    }

    const handleSubmit = async (event) => {
        event.preventDefault()

        if (saving) {
            return
        }

        const balance = Number(form.balance)
        const customerId = Number(form.customerId)

        if (!Number.isFinite(balance) || balance < 0) {
            setError('Please enter a valid opening balance.')
            return
        }

        if (!Number.isInteger(customerId) || customerId <= 0) {
            setError('Please select a valid customer.')
            return
        }

        setError('')
        setSuccess('')
        setSaving(true)

        try {
            await api.accounts.create({
                accountType: form.accountType,
                balance,
                customerId,
            })

            setForm({ ...INITIAL_FORM })
            setSuccess('Account created successfully.')

            await loadAccounts()
        } catch (err) {
            console.error('Failed to create account:', err)
            setError(err?.message || 'Failed to create account.')
        } finally {
            setSaving(false)
        }
    }

    const formatBalance = (balance) => {
        if (balance === null || balance === undefined || balance === '') {
            return '—'
        }

        const amount = Number(balance)

        if (!Number.isFinite(amount)) {
            return '—'
        }

        return amount.toLocaleString('en-IN', {
            style: 'currency',
            currency: 'INR',
            minimumFractionDigits: 2,
            maximumFractionDigits: 2,
        })
    }

    return (
        <div className="page">
            <div className="page-head">
                <div>
                    <h1>Accounts</h1>
                    <p>Create and manage customer bank accounts.</p>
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
                    <h2>Open Account</h2>

                    <form onSubmit={handleSubmit}>
                        <label htmlFor="accountType">
                            Account Type

                            <select
                                id="accountType"
                                name="accountType"
                                value={form.accountType}
                                onChange={handleChange}
                                disabled={saving}
                                required
                            >
                                {ACCOUNT_TYPES.map((type) => (
                                    <option key={type} value={type}>
                                        {type}
                                    </option>
                                ))}
                            </select>
                        </label>

                        <label htmlFor="balance">
                            Opening Balance

                            <input
                                id="balance"
                                type="number"
                                name="balance"
                                min="0"
                                step="0.01"
                                inputMode="decimal"
                                value={form.balance}
                                onChange={handleChange}
                                placeholder="Enter opening balance"
                                disabled={saving}
                                required
                            />
                        </label>

                        <label htmlFor="customerId">
                            Customer

                            <select
                                id="customerId"
                                name="customerId"
                                value={form.customerId}
                                onChange={handleChange}
                                disabled={saving || loadingCustomers}
                                required
                            >
                                <option value="">
                                    {loadingCustomers
                                        ? 'Loading customers...'
                                        : 'Select customer'}
                                </option>

                                {customers.map((customer) => (
                                    <option key={customer.id} value={customer.id}>
                                        {customer.id} — {customer.name}
                                    </option>
                                ))}
                            </select>
                        </label>

                        <button
                            type="submit"
                            className="primary"
                            disabled={
                                saving ||
                                loadingCustomers ||
                                customers.length === 0
                            }
                        >
                            {saving ? 'Creating...' : 'Create Account'}
                        </button>

                        {!loadingCustomers && customers.length === 0 && (
                            <p className="form-hint">
                                Create a customer before opening an account.
                            </p>
                        )}
                    </form>
                </section>

                <section className="panel">
                    <div className="panel-header">
                        <div>
                            <h2>Account List</h2>
                            <p>
                                {rows.length} account
                                {rows.length !== 1 ? 's' : ''}
                            </p>
                        </div>

                        <button
                            type="button"
                            onClick={loadAccounts}
                            disabled={loading}
                        >
                            {loading ? 'Loading...' : 'Refresh'}
                        </button>
                    </div>

                    <div className="table-wrap">
                        {loading ? (
                            <p>Loading accounts...</p>
                        ) : rows.length === 0 ? (
                            <p>No accounts found.</p>
                        ) : (
                            <table>
                                <thead>
                                <tr>
                                    <th>Account No.</th>
                                    <th>Type</th>
                                    <th>Balance</th>
                                    <th>Status</th>
                                </tr>
                                </thead>

                                <tbody>
                                {rows.map((account, index) => (
                                    <tr
                                        key={
                                            account.id ||
                                            account.accountNumber ||
                                            index
                                        }
                                    >
                                        <td>{account.accountNumber || '—'}</td>
                                        <td>{account.accountType || '—'}</td>
                                        <td>{formatBalance(account.balance)}</td>
                                        <td>
                                            {account.accountStatus ||
                                                account.status ||
                                                '—'}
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

export default Accounts
