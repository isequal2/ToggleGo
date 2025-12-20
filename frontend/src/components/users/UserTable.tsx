
import ActionsDropdown from '../common/ActionsDropdown'
import { useConfirmDialog } from '../../contexts/ConfirmDialogContext'
import { formatRole } from '../../utils/roleFormatter'
import { User } from '../../services/userService'

interface UserTableProps {
  users: User[]
  onEdit: (user: User) => void
  onAssignRoles: (id: string, roles: string[]) => void
  onResetPassword: (id: string) => void
  onToggleActive: (id: string, isActive: boolean) => void
  onApprove?: (user: User) => void
  onReject?: (user: User) => void
  onImpersonate?: (user: User) => void
}

export default function UserTable({
  users,
  onEdit,
  onAssignRoles,
  onResetPassword,
  onToggleActive,
  onApprove,
  onReject,
  onImpersonate
}: UserTableProps) {
  const confirm = useConfirmDialog()
  const formatDate = (dateString: string) => {
    const date = new Date(dateString)
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    })
  }

  if (users.length === 0) {
    return (
      <div className="bg-white rounded-lg shadow p-12 text-center">
        <p className="text-gray-500">No users found</p>
      </div>
    )
  }

  return (
    <div className="bg-white shadow sm:rounded-md overflow-visible">
      <table className="min-w-full divide-y divide-gray-200">
        <thead className="bg-gray-50">
          <tr>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              User / Tenant
            </th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              Name
            </th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              Roles
            </th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              Status
            </th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              Created
            </th>
            <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
              Actions
            </th>
          </tr>
        </thead>
        <tbody className="bg-white divide-y divide-gray-200">
          {users.map((user) => (
            <tr key={user.id} className="hover:bg-gray-50">
              <td className="px-6 py-4 whitespace-nowrap">
                <div className="text-sm font-medium text-gray-900">{user.email}</div>
                {user.tenantId && (
                  <div className="text-xs text-gray-500">Tenant: {user.tenantId}</div>
                )}
              </td>
              <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                {user.firstName} {user.lastName}
              </td>
              <td className="px-6 py-4 whitespace-nowrap">
                <div className="flex flex-wrap gap-1">
                  {user.roles.map((role) => (
                    <span
                      key={role}
                      className="px-2 py-1 text-xs rounded-full bg-blue-100 text-blue-800"
                    >
                      {formatRole(role)}
                    </span>
                  ))}
                </div>
              </td>
              <td className="px-6 py-4 whitespace-nowrap">
                <div className="flex flex-col space-y-1">
                  <span className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full w-fit ${user.isActive
                    ? 'bg-green-100 text-green-800'
                    : 'bg-gray-100 text-gray-800'
                    }`}>
                    {user.isActive ? 'Active' : 'Inactive'}
                  </span>
                  {user.approvalStatus && user.approvalStatus !== 'APPROVED' && (
                    <span className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full w-fit ${user.approvalStatus === 'PENDING_APPROVAL'
                      ? 'bg-yellow-100 text-yellow-800'
                      : 'bg-red-100 text-red-800'
                      }`}>
                      {user.approvalStatus === 'PENDING_APPROVAL' ? 'Pending' : 'Rejected'}
                    </span>
                  )}
                </div>
              </td>
              <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                {formatDate(user.createdAt)}
              </td>
              <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                <ActionsDropdown
                  actions={[
                    ...(user.approvalStatus === 'PENDING_APPROVAL' && onApprove ? [{
                      label: 'Approve',
                      onClick: () => onApprove(user),
                      variant: 'success' as const,
                      icon: (
                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                        </svg>
                      )
                    }] : []),
                    ...(user.approvalStatus === 'PENDING_APPROVAL' && onReject ? [{
                      label: 'Reject',
                      onClick: () => onReject(user),
                      variant: 'danger' as const,
                      icon: (
                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                        </svg>
                      )
                    }] : []),
                    {
                      label: 'Edit',
                      onClick: () => onEdit(user),
                      variant: 'info',
                      icon: (
                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                        </svg>
                      )
                    },
                    {
                      label: 'Assign Roles',
                      onClick: () => {
                        const roles = prompt('Enter comma-separated roles:', user.roles.join(','))
                        if (roles) {
                          onAssignRoles(user.id, roles.split(',').map(r => r.trim()))
                        }
                      },
                      variant: 'default',
                      icon: (
                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z" />
                        </svg>
                      )
                    },
                    {
                      label: user.isActive ? 'Deactivate' : 'Activate',
                      onClick: async () => {
                        const confirmed = await confirm({
                          title: user.isActive ? 'Deactivate User' : 'Activate User',
                          message: `Are you sure you want to ${user.isActive ? 'deactivate' : 'activate'} ${user.email}?`,
                          confirmLabel: user.isActive ? 'Deactivate' : 'Activate',
                          variant: user.isActive ? 'warning' : 'success'
                        })
                        if (confirmed) {
                          onToggleActive(user.id, !user.isActive)
                        }
                      },
                      variant: user.isActive ? 'warning' : 'success',
                      icon: user.isActive ? (
                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636" />
                        </svg>
                      ) : (
                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                      )
                    },
                    {
                      label: 'Reset Password',
                      onClick: async () => {
                        const confirmed = await confirm({
                          title: 'Reset Password',
                          message: `Reset password for ${user.email}?`,
                          confirmLabel: 'Reset',
                          variant: 'warning'
                        })
                        if (confirmed) {
                          onResetPassword(user.id)
                        }
                      },
                      variant: 'warning',
                      icon: (
                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 7a2 2 0 012 2m4 0a6 6 0 01-7.743 5.743L11 17H9v2H7v2H4a1 1 0 01-1-1v-2.586a1 1 0 01.293-.707l5.964-5.964A6 6 0 1121 9z" />
                        </svg>
                      )
                    },
                    ...(onImpersonate ? [{
                      label: 'Impersonate',
                      onClick: () => onImpersonate(user),
                      variant: 'info' as const,
                      icon: (
                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M16 12a4 4 0 10-8 0 4 4 0 008 0zm0 0v1.5a2.5 2.5 0 005 0V12a9 9 0 10-9 9m4.5-1.206a8.959 8.959 0 01-4.5 1.207" />
                        </svg>
                      )
                    }] : [])
                  ]}
                />
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

