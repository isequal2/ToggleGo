import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { userService } from '../../services/userService'
import UserTable from '../../components/users/UserTable'
import UserForm from '../../components/users/UserForm'
import Pagination from '../../components/common/Pagination'
import RequirePermission from '../../components/common/RequirePermission'
import { Permission } from '../../services/permissionService'

export default function UserManagement() {
  const queryClient = useQueryClient()
  const [page, setPage] = useState(0)
  const [size] = useState(20)
  const [emailFilter, setEmailFilter] = useState<string>('')
  const [showForm, setShowForm] = useState(false)
  const [editingUser, setEditingUser] = useState<any>(null)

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
      </div>
    </RequirePermission>
  )
}

