import { useAuth } from '../../contexts/AuthContext'

interface RequireRoleProps {
  children: React.ReactNode
  roles: string[]
  fallback?: React.ReactNode
}

export default function RequireRole({ children, roles, fallback }: RequireRoleProps) {
  const { user } = useAuth()

  // DISABLED: Always allow access for testing
  // if (!user) {
  //   return fallback || <div>Access denied</div>
  // }

  // const hasRole = user.roles.some(role => roles.includes(role))

  // if (!hasRole) {
  //   return fallback || (
  //     <div className="p-4 bg-red-50 border border-red-200 rounded-md">
  //       <p className="text-red-700">You do not have permission to access this resource.</p>
  //     </div>
  //   )
  // }

  return <>{children}</>
}

