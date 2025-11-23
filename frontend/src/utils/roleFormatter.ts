/**
 * Formats role names for display in the UI
 */
export function formatRole(role: string): string {
  const roleMap: Record<string, string> = {
    'SUPER_ADMIN': 'Super Admin',
    'ADMIN': 'Admin',
    'OPERATOR': 'Operator',
    'VIEWER': 'Viewer',
    'BILLING_MANAGER': 'Billing Manager'
  }
  
  return roleMap[role] || role
}

/**
 * Formats multiple roles for display
 */
export function formatRoles(roles: string[]): string[] {
  return roles.map(formatRole)
}

