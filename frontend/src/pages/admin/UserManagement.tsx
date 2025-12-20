import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { userService, User } from '../../services/userService'
import UserTable from '../../components/users/UserTable'
import UserForm from '../../components/users/UserForm'
import Pagination from '../../components/common/Pagination'
import RequirePermission from '../../components/common/RequirePermission'
import { Permission } from '../../services/permissionService'
import { useConfirmDialog } from '../../contexts/ConfirmDialogContext'
import { useAuth } from '../../contexts/AuthContext'

const AVAILABLE_ROLES = ['ADMIN', 'OPERATOR', 'VIEWER', 'BILLING_MANAGER']

export default function UserManagement() {
  const queryClient = useQueryClient()
  const confirm = useConfirmDialog()
  const { user: currentUser, startImpersonation } = useAuth()
  const [page, setPage] = useState(0)
  const [size] = useState(20)
  const [emailFilter, setEmailFilter] = useState<string>('')
  const [showForm, setShowForm] = useState(false)
  const [editingUser, setEditingUser] = useState<any>(null)

  // Approval state
  const [approvingUser, setApprovingUser] = useState<User | null>(null)
  const [selectedRoles, setSelectedRoles] = useState<string[]>(['ADMIN'])

  const { data, isLoading } = useQuery({
    queryKey: ['users', page, size, emailFilter],
    queryFn: () => userService.listUsers(page, size, emailFilter || undefined)
  })

  const createMutation = useMutation({
    mutationFn: (userData: any) => userService.createUser(userData),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] })
      setShowForm(false)
    }
  })

  const updateMutation = useMutation({
    mutationFn: ({ id, ...data }: any) => userService.updateUser(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] })
      setShowForm(false)
      setEditingUser(null)
    }
  })

  const assignRolesMutation = useMutation({
    mutationFn: ({ id, roles }: { id: string; roles: string[] }) =>
      userService.assignRoles(id, roles),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] })
    }
  })

  const resetPasswordMutation = useMutation({
    mutationFn: ({ id, newPassword }: { id: string; newPassword: string }) =>
      userService.resetPassword(id, newPassword),
    onSuccess: () => {
      alert('Password reset successfully')
    }
  })

  const toggleActiveMutation = useMutation({
    mutationFn: ({ id, isActive }: { id: string; isActive: boolean }) =>
      userService.updateUser(id, { isActive }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] })
    }
  })

  const approveMutation = useMutation({
    mutationFn: ({ id, roles }: { id: string; roles: string[] }) => userService.approveUser(id, roles),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] })
      setApprovingUser(null)
      setSelectedRoles(['ADMIN'])
    }
  })

  const rejectMutation = useMutation({
    mutationFn: (id: string) => userService.rejectUser(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] })
    }
  })

  const handleRoleToggle = (role: string) => {
    setSelectedRoles(prev =>
      prev.includes(role)
        ? prev.filter(r => r !== role)
        : [...prev, role]
    )
  }

  return (
    <RequirePermission permission={Permission.USERS_VIEW}>
      <div className="px-4 py-6 sm:px-0">
        <div className="flex justify-between items-center mb-6">
          <h2 className="text-2xl font-bold">User Management</h2>
          <RequirePermission permission={Permission.USERS_MANAGE}>
            <button
              onClick={() => {
                setEditingUser(null)
                setShowForm(true)
              }}
              className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700"
            >
              Create User
            </button>
          </RequirePermission>
        </div>

        <div className="bg-white p-4 rounded-lg shadow mb-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Email
              </label>
              <input
                type="text"
                value={emailFilter}
                onChange={(e) => {
                  setEmailFilter(e.target.value)
                  setPage(0)
                }}
                placeholder="Search by email..."
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
              />
            </div>
            <div className="flex items-end">
              <button
                onClick={() => {
                  setEmailFilter('')
                  setPage(0)
                }}
                className="w-full px-4 py-2 bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200"
              >
                Reset Filter
              </button>
            </div>
          </div>
        </div>

        {isLoading && (
          <div className="text-center py-12">
            <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
          </div>
        )}

        {data && (
          <>
            <UserTable
              users={data.content}
              onEdit={(user) => {
                setEditingUser(user)
                setShowForm(true)
              }}
              onAssignRoles={(id, roles) => assignRolesMutation.mutate({ id, roles })}
              onResetPassword={(id) => {
                const newPassword = prompt('Enter new password:')
                if (newPassword) {
                  resetPasswordMutation.mutate({ id, newPassword })
                }
              }}
              onToggleActive={(id, isActive) => toggleActiveMutation.mutate({ id, isActive })}
              onApprove={(user) => {
                setApprovingUser(user)
                setSelectedRoles(['ADMIN'])
              }}
              onReject={async (user) => {
                const ok = await confirm({
                  title: 'Reject User',
                  message: `Reject ${user.firstName} ${user.lastName} (${user.email})?`,
                  confirmLabel: 'Reject',
                  variant: 'danger'
                })
                if (ok) {
                  rejectMutation.mutate(user.id)
                }
              }}
              onImpersonate={currentUser?.roles?.includes('SUPER_ADMIN') ? (user) => startImpersonation(user.id, user.tenantId) : undefined}
            />

            <Pagination
              currentPage={page}
              totalPages={data.totalPages}
              totalElements={data.totalElements}
              pageSize={size}
              onPageChange={setPage}
            />
          </>
        )}

        {showForm && (
          <UserForm
            user={editingUser}
            onSave={(userData) => {
              if (editingUser) {
                updateMutation.mutate({ id: editingUser.id, ...userData })
              } else {
                createMutation.mutate(userData)
              }
            }}
            onCancel={() => {
              setShowForm(false)
              setEditingUser(null)
            }}
          />
        )}

        {/* Approval Modal */}
        {approvingUser && (
          <div className="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50 flex items-center justify-center">
            <div className="bg-white rounded-lg shadow-xl p-6 w-full max-w-md">
              <h3 className="text-lg font-medium text-gray-900 mb-4">
                Approve User: {approvingUser.email}
              </h3>

              <div className="mb-4">
                <p className="text-sm text-gray-500 mb-2">Select roles to assign:</p>
                <div className="space-y-2">
                  {AVAILABLE_ROLES.map(role => (
                    <label key={role} className="flex items-center space-x-2">
                      <input
                        type="checkbox"
                        checked={selectedRoles.includes(role)}
                        onChange={() => handleRoleToggle(role)}
                        className="rounded text-indigo-600 focus:ring-indigo-500"
                      />
                      <span className="text-sm text-gray-700">{role}</span>
                    </label>
                  ))}
                </div>
              </div>

              <div className="flex justify-end space-x-3">
                <button
                  onClick={() => setApprovingUser(null)}
                  className="px-4 py-2 bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  onClick={() => approveMutation.mutate({ id: approvingUser.id, roles: selectedRoles })}
                  disabled={approveMutation.isPending || selectedRoles.length === 0}
                  className="px-4 py-2 bg-green-600 text-white rounded-md hover:bg-green-700 disabled:opacity-50"
                >
                  {approveMutation.isPending ? 'Approving...' : 'Confirm Approval'}
                </button>
              </div>
            </div>
          </div>
        )}
      </div>
    </RequirePermission>
  )
}

