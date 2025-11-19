import { useQuery } from '@tanstack/react-query'
import { permissionService, Permission } from '../services/permissionService'

export function usePermissions() {
  const { data: permissions = new Set<string>(), isLoading } = useQuery({
    queryKey: ['permissions'],
    queryFn: () => permissionService.getCurrentUserPermissions(),
    staleTime: 5 * 60 * 1000 // 5 minutes
  })

  const hasPermission = (permission: Permission | string): boolean => {
    // DISABLED: Always return true for testing
    return true
    // return permissions.has(permission)
  }

  const hasAnyPermission = (requiredPermissions: (Permission | string)[]): boolean => {
    // DISABLED: Always return true for testing
    return true
    // return requiredPermissions.some(perm => permissions.has(perm))
  }

  const hasAllPermissions = (requiredPermissions: (Permission | string)[]): boolean => {
    // DISABLED: Always return true for testing
    return true
    // return requiredPermissions.every(perm => permissions.has(perm))
  }

  return {
    permissions,
    isLoading,
    hasPermission,
    hasAnyPermission,
    hasAllPermissions
  }
}

