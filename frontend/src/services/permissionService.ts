import axios from 'axios'

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json'
  }
})

export enum Permission {
  FILES_VIEW = 'FILES_VIEW',
  FILES_UPLOAD = 'FILES_UPLOAD',
  FILES_DELETE = 'FILES_DELETE',
  MAPPINGS_VIEW = 'MAPPINGS_VIEW',
  MAPPINGS_CREATE = 'MAPPINGS_CREATE',
  MAPPINGS_EDIT = 'MAPPINGS_EDIT',
  MAPPINGS_DELETE = 'MAPPINGS_DELETE',
  TRANSFORMATIONS_VIEW = 'TRANSFORMATIONS_VIEW',
  TRANSFORMATIONS_SIMULATE = 'TRANSFORMATIONS_SIMULATE',
  TRANSFORMATIONS_RETRY = 'TRANSFORMATIONS_RETRY',
  BANKS_VIEW = 'BANKS_VIEW',
  BANKS_MANAGE = 'BANKS_MANAGE',
  TENANTS_VIEW = 'TENANTS_VIEW',
  TENANTS_MANAGE = 'TENANTS_MANAGE',
  USERS_VIEW = 'USERS_VIEW',
  USERS_MANAGE = 'USERS_MANAGE',
  BILLING_VIEW = 'BILLING_VIEW',
  BILLING_MANAGE = 'BILLING_MANAGE',
  AUDIT_VIEW = 'AUDIT_VIEW'
}

export const permissionService = {
  async getCurrentUserPermissions(): Promise<Set<string>> {
    const response = await api.get('/permissions/current')
    return new Set(response.data)
  }
}

