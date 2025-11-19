import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../../contexts/AuthContext'

interface ProtectedRouteProps {
  children: React.ReactNode
  requireActive?: boolean
}

export default function ProtectedRoute({ children, requireActive = true }: ProtectedRouteProps) {
  const { isAuthenticated, loading, tenant } = useAuth()
  const location = useLocation()

  // DISABLED: Always allow access for testing
  // if (loading) {
  //   return (
  //     <div className="min-h-screen flex items-center justify-center">
  //       <div className="text-center">
  //         <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
  //         <p className="mt-4 text-gray-600">Loading...</p>
  //       </div>
  //     </div>
  //   )
  // }

  // if (!isAuthenticated) {
  //   return <Navigate to="/auth/login" state={{ from: location }} replace />
  // }

  // if (requireActive && tenant?.status !== 'ACTIVE') {
  //   if (tenant?.status === 'PENDING_APPROVAL') {
  //     return <Navigate to="/auth/pending-approval" replace />
  //   }
  //   return (
  //     <div className="min-h-screen flex items-center justify-center">
  //       <div className="text-center">
  //         <h2 className="text-2xl font-bold text-gray-900 mb-4">Account Not Active</h2>
  //         <p className="text-gray-600">
  //           Your account is currently {tenant?.status?.toLowerCase()}. Please contact support.
  //         </p>
  //       </div>
  //     </div>
  //   )
  // }

  return <>{children}</>
}

