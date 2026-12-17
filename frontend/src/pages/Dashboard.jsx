import { useEffect, useState } from 'react'
import { api } from '../services/api'

const INITIAL_STATS = {
    customers: 0,
    accounts: 0,
    users: 0,
}

function Dashboard() {
    const [stats, setStats] = useState(INITIAL_STATS)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    useEffect(() => {
        let mounted = true

        const loadDashboard = async () => {
            setLoading(true)
            setError('')

            const results = await Promise.allSettled([
                api.customers.all(),
                api.accounts.all(),
                api.users.all(),
            ])

            if (!mounted) {
                return
            }

            const [customersResult, accountsResult, usersResult] = results

            const customers =
                customersResult.status === 'fulfilled' &&
                Array.isArray(customersResult.value)
                    ? customersResult.value.length
                    : 0

            const accounts =
                accountsResult.status === 'fulfilled' &&
                Array.isArray(accountsResult.value)
                    ? accountsResult.value.length
                    : 0

            const users =
                usersResult.status === 'fulfilled' &&
                Array.isArray(usersResult.value)
                    ? usersResult.value.length
                    : 0

            setStats({
                customers,
                accounts,
                users,
            })

            const failedRequests = results.filter(
                (result) => result.status === 'rejected',
            )

            if (failedRequests.length > 0) {
                console.error(
                    'Dashboard request failures:',
                    failedRequests.map((result) => result.reason),
                )

                setError('Some dashboard data could not be loaded.')
            }

            setLoading(false)
        }

        loadDashboard()

        return () => {
            mounted = false
        }
    }, [])

    return (
        <div className="dashboard">
            <div className="page-head">
                <div>
                    <h1>Dashboard</h1>
                    <p>Overview of your banking system.</p>
                </div>
            </div>

            {error && (
                <div
                    className="error-message"
                    role="alert"
                    aria-live="polite"
                >
                    {error}
                </div>
            )}

            <div className="stats">
                <div className="stat">
                    <span>Customers</span>
                    <strong>{loading ? '—' : stats.customers}</strong>
                </div>

                <div className="stat">
                    <span>Accounts</span>
                    <strong>{loading ? '—' : stats.accounts}</strong>
                </div>

                <div className="stat">
                    <span>Users</span>
                    <strong>{loading ? '—' : stats.users}</strong>
                </div>
            </div>

            <div className="panel">
                <h2>Quick Overview</h2>

                <p>
                    Use the sidebar to manage customers, accounts, and users.
                </p>
            </div>
        </div>
    )
}

export default Dashboard
