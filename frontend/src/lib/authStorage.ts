export const TOKEN_KEY = 'token'
export const USER_KEY = 'auth-user'

export const getStoredToken = () => localStorage.getItem(TOKEN_KEY) ?? sessionStorage.getItem(TOKEN_KEY)

export const getStoredUser = () => localStorage.getItem(USER_KEY) ?? sessionStorage.getItem(USER_KEY)
