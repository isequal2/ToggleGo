import { usePermissions } from '../../hooks/usePermissions'
import { Permission } from '../../services/permissionService'

interface RequirePermissionProps {
  children: React.ReactNode
  permission: Permission | string
  fallback?: React.ReactNode
  requireAll?: boolean
  permissions?: (Permission | string)[]
}

export default function RequirePermission({
  children,
  permission,
  fallback,
  requireAll = false,
  permissions: permissionsList
}: RequirePermissionProps) {
  const { hasPermission, hasAnyPermission, hasAllPermissions, isLoading } = usePermissions()

  if (isLoading) {
    return <div className="animate-pulse">Loading...</div>
  }

  let hasAccess = false

  if (permissionsList && permissionsList.length > 0) {
    hasAccess = requireAll
      ? hasAllPermissions(permissionsList)
      : hasAnyPermission(permissionsList)
  } else {
    hasAccess = hasPermission(permission)
  }

  if (!hasAccess) {
    return fallback || (
      <div className="p-4 bg-red-50 border border-red-200 rounded-md">
        <p className="text-red-700">You do not have permission to access this resource.</p>
      </div>
    )
  }

  return <>{children}</>
}

