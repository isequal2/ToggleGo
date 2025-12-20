import api from './api'

export interface SignupRequest {
  companyName: string
  domain: string
  contactEmail: string
  contactPhone?: string
  email: string
  firstName: string
  lastName: string
  password: string
}

export interface UserSignupRequest {
  tenantId?: string
  domain?: string
  email: string
  firstName: string
  lastName: string
  password: string
}

export interface Tenant {
  id: string
  tenantId: string
  name: string
  domain?: string
  contactEmail: string
  contactPhone?: string
  status: 'PENDING_APPROVAL' | 'ACTIVE' | 'SUSPENDED' | 'INACTIVE'
  subscriptionPlan: string
  user?: User
}

export interface User {
  id: string
  email: string
  firstName?: string
  lastName?: string
  roles: string[]
  isActive: boolean
}

export interface LoginResponse {
  token: string
  user: User
  tenant: Tenant
}

export const authService = {
  async signup(data: SignupRequest) {
    const response = await api.post('/auth/signup', data)
    return response.data
  },

  async signupUser(data: UserSignupRequest) {
    const response = await api.post('/auth/signup-user', data)
    return response.data
  },

  async login(email: string, password: string): Promise<LoginResponse> {
    const response = await api.post('/auth/login', { email, password })
    return response.data
  },

  async getCurrentTenant(): Promise<Tenant> {
    const response = await api.get('/auth/current-tenant')
    return response.data
  },

  async getCurrentUser(): Promise<User> {
    const response = await api.get('/auth/current-user')
    return response.data
  },

  // Keycloak login redirect (for production)
  getKeycloakLoginUrl(redirectUri: string): string {
    // This would be configured based on your Keycloak setup
    const keycloakUrl = import.meta.env.VITE_KEYCLOAK_AUTH_URL || 'http://localhost:8080/realms/togglegopayments/protocol/openid-connect/auth'
    const clientId = import.meta.env.VITE_KEYCLOAK_CLIENT_ID || 'togglegopayments-client'
    const params = new URLSearchParams({
      client_id: clientId,
      redirect_uri: redirectUri,
      response_type: 'code',
      scope: 'openid profile email'
    })
    return `${keycloakUrl}?${params.toString()}`
  }
}

