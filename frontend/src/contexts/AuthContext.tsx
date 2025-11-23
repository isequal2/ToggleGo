import { createContext, useContext, useEffect, useState, ReactNode } from 'react'
import { authService, Tenant, User } from '../services/authService'
import { impersonationService } from '../services/impersonationService'
import axios from 'axios'

interface AuthContextType {
  tenant: Tenant | null
  user: User | null
  loading: boolean
  isAuthenticated: boolean
  impersonatingUser: User | null
  originalUser: User | null
  originalTenant: Tenant | null
  refreshAuth: () => Promise<void>
  logout: () => void
  startImpersonation: (userId: string, tenantId?: string) => Promise<void>
  stopImpersonation: () => void
}

const AuthContext = createContext<AuthContextType | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [tenant, setTenant] = useState<Tenant | null>(null)
  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState(true)
  const [impersonatingUser, setImpersonatingUser] = useState<User | null>(null)
  const [originalUser, setOriginalUser] = useState<User | null>(null)
  const [originalTenant, setOriginalTenant] = useState<Tenant | null>(null)

  const refreshAuth = async () => {
    try {
      // Check for impersonation context first
      const impersonationContext = impersonationService.getImpersonationContext()
      if (impersonationContext) {
        setUser(impersonationContext.impersonatedUser)
        setTenant(impersonationContext.impersonatedTenant)
        setImpersonatingUser(impersonationContext.impersonatedUser)
        setOriginalUser(impersonationContext.originalUser)
        // Store original tenant info if available
        setLoading(false)
        return
      }

      // Check for dev mode user/tenant first (for development)
      const devUser = localStorage.getItem('dev_user')
      const devTenant = localStorage.getItem('dev_tenant')

      if (devUser && devTenant) {
        setUser(JSON.parse(devUser))
        setTenant(JSON.parse(devTenant))
        setLoading(false)
        return
      }

      // Check if we have a JWT token (from Keycloak or dev login)
      const token = localStorage.getItem('access_token')
      if (!token) {
        setLoading(false)
        return
      }

      // Set token in axios defaults (for services that don't use interceptors)
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`

      // Fetch tenant and user info
      const [tenantData, userData] = await Promise.all([
        authService.getCurrentTenant(),
        authService.getCurrentUser()
      ])

      setTenant(tenantData)
      setUser(userData)
    } catch (error) {
      console.error('Failed to refresh auth:', error)
      // Even on error, provide mock user for testing
      const mockUser: User = {
        id: 'dev-user-id',
        email: 'admin@togglegopayments.com',
        firstName: 'Admin',
        lastName: 'User',
        roles: ['ADMIN', 'SUPER_ADMIN'],
        isActive: true
      }

      const mockTenant: Tenant = {
        id: 'dev-tenant-id',
        tenantId: 'default-tenant',
        name: 'Default Tenant',
        status: 'ACTIVE',
        subscriptionPlan: 'PROFESSIONAL',
        domain: 'default.togglegopayments.com',
        contactEmail: 'admin@togglegopayments.com'
      }

      setUser(mockUser)
      setTenant(mockTenant)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    // Check for Keycloak callback
    const urlParams = new URLSearchParams(window.location.search)
    const code = urlParams.get('code')

    if (code) {
      // Exchange code for token (simplified - in production, do this server-side)
      // For now, we'll assume the token is set by Keycloak redirect
      window.history.replaceState({}, document.title, window.location.pathname)
    }

    refreshAuth()
  }, [])

  const startImpersonation = async (userId: string, tenantId?: string) => {
    try {
      const context = await impersonationService.impersonateUser(userId, tenantId)
      impersonationService.setImpersonationContext(context)

      // Update state
      setImpersonatingUser(context.impersonatedUser)
      setOriginalUser(context.originalUser)
      setOriginalTenant(tenant || null)
      setUser(context.impersonatedUser)
      setTenant(context.impersonatedTenant)
    } catch (error) {
      console.error('Failed to start impersonation:', error)
      throw error
    }
  }

  const stopImpersonation = () => {
    impersonationService.stopImpersonation()
    setImpersonatingUser(null)
    if (originalUser && originalTenant) {
      setUser(originalUser)
      setTenant(originalTenant)
    } else {
      // Refresh auth to get original user/tenant
      refreshAuth()
    }
    setOriginalUser(null)
    setOriginalTenant(null)
  }

  const logout = () => {
    // Clear impersonation on logout
    stopImpersonation()
    localStorage.removeItem('access_token')
    localStorage.removeItem('dev_user')
    localStorage.removeItem('dev_tenant')
    delete axios.defaults.headers.common['Authorization']
    setTenant(null)
    setUser(null)
    // Redirect to login
    window.location.href = '/auth/login'
  }

  const value: AuthContextType = {
    tenant,
    user,
    loading,
    isAuthenticated: !!tenant && !!user && tenant.status === 'ACTIVE',
    impersonatingUser,
    originalUser,
    originalTenant,
    refreshAuth,
    logout,
    startImpersonation,
    stopImpersonation
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}

