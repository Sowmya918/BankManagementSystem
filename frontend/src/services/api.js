const DEFAULT_API_BASE_URL = 'http://localhost:8080/api/v1'
const REQUEST_TIMEOUT = 15_000

const API_BASE = (
    import.meta.env.VITE_API_BASE_URL || DEFAULT_API_BASE_URL
).replace(/\/+$/, '')

/**
 * Safely converts different backend error formats into a readable message.
 */
function extractErrorMessage(data, status) {
    if (!data) {
        return `Request failed (${status})`
    }

    if (typeof data === 'string') {
        return data || `Request failed (${status})`
    }

    if (data.message) {
        return data.message
    }

    if (data.error) {
        return data.error
    }

    // Spring Boot validation/error responses
    if (Array.isArray(data.errors) && data.errors.length > 0) {
        return data.errors
            .map((error) => {
                if (typeof error === 'string') {
                    return error
                }

                return (
                    error.defaultMessage ||
                    error.message ||
                    error.error ||
                    JSON.stringify(error)
                )
            })
            .join(', ')
    }

    if (Array.isArray(data.message)) {
        return data.message.join(', ')
    }

    return `Request failed (${status})`
}

/**
 * Parses the backend response safely.
 */
async function parseResponse(response) {
    const text = await response.text()

    if (!text) {
        return null
    }

    try {
        return JSON.parse(text)
    } catch {
        return text
    }
}

/**
 * Generic API request handler.
 */
async function request(path, options = {}) {
    const controller = new AbortController()
    const timeoutId = setTimeout(() => {
        controller.abort()
    }, REQUEST_TIMEOUT)

    try {
        const token = localStorage.getItem('token')

        const {
            method = 'GET',
            body,
            headers = {},
            signal,
            ...restOptions
        } = options

        /*
         * If the caller supplies its own AbortSignal, we still keep
         * the application-level timeout as the default protection.
         */
        const requestHeaders = {
            Accept: 'application/json',
            ...headers,
        }

        /*
         * Only add Content-Type when a request actually has a body.
         */
        if (body !== undefined && body !== null) {
            requestHeaders['Content-Type'] = 'application/json'
        }

        /*
         * Authentication header is controlled centrally.
         */
        if (token) {
            requestHeaders.Authorization = `Bearer ${token}`
        }

        const response = await fetch(`${API_BASE}${path}`, {
            method,
            ...restOptions,
            headers: requestHeaders,
            body,
            signal: signal || controller.signal,
        })

        const data = await parseResponse(response)

        if (!response.ok) {
            const message = extractErrorMessage(data, response.status)

            const error = new Error(message)

            error.status = response.status
            error.data = data

            /*
             * Useful for frontend authentication handling.
             */
            error.isUnauthorized = response.status === 401
            error.isForbidden = response.status === 403

            throw error
        }

        return data
    } catch (error) {
        if (error?.name === 'AbortError') {
            throw new Error(
                'Request timed out. Please check your connection and try again.'
            )
        }

        /*
         * fetch() throws TypeError for network/CORS failures.
         */
        if (error instanceof TypeError) {
            throw new Error(
                'Unable to connect to the server. Please check your connection.'
            )
        }

        throw error
    } finally {
        clearTimeout(timeoutId)
    }
}

export const api = {
    // =========================
    // USERS
    // =========================
    users: {
        all: () =>
            request('/user/all'),

        byId: (id) =>
            request(`/user/${encodeURIComponent(id)}`),

        byUsername: (username) =>
            request('/user', {
                headers: {
                    username,
                },
            }),

        signup: (body) =>
            request('/user/signup', {
                method: 'POST',
                body: JSON.stringify(body),
            }),

        signin: (body) =>
            request('/user/signin', {
                method: 'POST',
                body: JSON.stringify(body),
            }),

        update: (body) =>
            request('/user', {
                method: 'PUT',
                body: JSON.stringify(body),
            }),

        updatePassword: (body) =>
            request('/user', {
                method: 'PATCH',
                body: JSON.stringify(body),
            }),

        remove: (username) =>
            request('/user', {
                method: 'DELETE',
                headers: {
                    username,
                },
            }),
    },

    // =========================
    // CUSTOMERS
    // =========================
    customers: {
        all: () =>
            request('/customers/all'),

        byId: (id) =>
            request(`/customers/${encodeURIComponent(id)}`),

        byEmail: (email) =>
            request('/customers', {
                headers: {
                    email,
                },
            }),

        create: (body) =>
            request('/customers/create', {
                method: 'POST',
                body: JSON.stringify(body),
            }),

        update: (id, body) =>
            request(`/customers/${encodeURIComponent(id)}`, {
                method: 'PUT',
                body: JSON.stringify(body),
            }),

        remove: (id) =>
            request(`/customers/${encodeURIComponent(id)}`, {
                method: 'DELETE',
            }),
    },

    // =========================
    // ACCOUNTS
    // =========================
    accounts: {
        all: () =>
            request('/account/all'),

        byId: (id) =>
            request(`/account/${encodeURIComponent(id)}`),

        byNumber: (accountNumber) =>
            request('/account', {
                headers: {
                    accountNumber,
                },
            }),

        byCustomer: (customerId) =>
            request(
                `/account/customer/${encodeURIComponent(customerId)}`
            ),

        create: (body) =>
            request('/account', {
                method: 'POST',
                body: JSON.stringify(body),
            }),
    },
}
