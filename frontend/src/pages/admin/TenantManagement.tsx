import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { tenantService } from '../../services/tenantService'
import RequireRole from '../../components/common/RequireRole'
import Pagination from '../../components/common/Pagination'
import { useConfirmDialog } from '../../contexts/ConfirmDialogContext'

export default function TenantManagement() {
  const queryClient = useQueryClient()
  const [page, setPage] = useState(0)
  const [size] = useState(20)
  const [statusFilter, setStatusFilter] = useState<string>('')
  const confirm = useConfirmDialog()

  const { data, isLoading } = useQuery({
    queryKey: ['tenants', page, size, statusFilter],
    queryFn: () => tenantService.listTenants(page, size, statusFilter || undefined)
  })

  const approveMutation = useMutation({
    mutationFn: (id: string) => tenantService.approveTenant(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['tenants'] })
    }
  })

  const suspendMutation = useMutation({
    mutationFn: (id: string) => tenantService.suspendTenant(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['tenants'] })
    }
  })

  const rejectMutation = useMutation({
    mutationFn: (id: string) => tenantService.rejectTenant(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['tenants'] })
    }
  })

  return (
    <RequireRole roles={['SUPER_ADMIN']}>
      <div className="px-4 py-6 sm:px-0">
        <h2 className="text-2xl font-bold mb-6">Tenant Management</h2>

        <div className="bg-white p-4 rounded-lg shadow mb-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">
                Status
              </label>
              <select
                value={statusFilter}
                onChange={(e) => {
                  setStatusFilter(e.target.value)
                  setPage(0)
                }}
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
              >
                <option value="">All</option>
                <option value="PENDING_APPROVAL">Pending Approval</option>
                <option value="ACTIVE">Active</option>
                <option value="SUSPENDED">Suspended</option>
                <option value="INACTIVE">Inactive</option>
              </select>
            </div>
            <div className="flex items-end">
              <button
                onClick={() => {
                  setStatusFilter('')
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
            <div className="bg-white shadow overflow-hidden sm:rounded-md">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Name
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Domain
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Contact Email
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Status
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Plan
                    </th>
                    <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Actions
                    </th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {data.content.map((tenant) => (
                    <tr key={tenant.id} className="hover:bg-gray-50">
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div className="text-sm font-medium text-gray-900">{tenant.name}</div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {tenant.domain || '-'}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {tenant.contactEmail}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <span className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                          tenant.status === 'ACTIVE' ? 'bg-green-100 text-green-800' :
                          tenant.status === 'PENDING_APPROVAL' ? 'bg-yellow-100 text-yellow-800' :
                          tenant.status === 'SUSPENDED' ? 'bg-red-100 text-red-800' :
                          'bg-gray-100 text-gray-800'
                        }`}>
                          {tenant.status}
                        </span>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        {tenant.subscriptionPlan}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                        {tenant.status === 'PENDING_APPROVAL' && (
                          <>
                            <button
                              onClick={async () => {
                                const ok = await confirm({
                                  title: 'Approve Tenant',
                                  message: `Approve ${tenant.name}?`,
                                  confirmLabel: 'Approve',
                                  variant: 'success'
                                })
                                if (ok) {
                                  approveMutation.mutate(tenant.id)
                                }
                              }}
                              className="text-green-600 hover:text-green-900 mr-4"
                            >
                              Approve
                            </button>
                            <button
                              onClick={async () => {
                                const ok = await confirm({
                                  title: 'Reject Tenant',
                                  message: `Reject ${tenant.name}?`,
                                  confirmLabel: 'Reject',
                                  variant: 'danger'
                                })
                                if (ok) {
                                  rejectMutation.mutate(tenant.id)
                                }
                              }}
                              className="text-red-600 hover:text-red-900 mr-4"
                            >
                              Reject
                            </button>
                          </>
                        )}
                        {tenant.status === 'ACTIVE' && (
                          <button
                            onClick={async () => {
                              const ok = await confirm({
                                title: 'Suspend Tenant',
                                message: `Suspend ${tenant.name}?`,
                                confirmLabel: 'Suspend',
                                variant: 'warning'
                              })
                              if (ok) {
                                suspendMutation.mutate(tenant.id)
                              }
                            }}
                            className="text-yellow-600 hover:text-yellow-900"
                          >
                            Suspend
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <Pagination
              currentPage={page}
              totalPages={data.totalPages}
              totalElements={data.totalElements}
              pageSize={size}
              onPageChange={setPage}
            />
          </>
        )}
      </div>
    </RequireRole>
  )
}

