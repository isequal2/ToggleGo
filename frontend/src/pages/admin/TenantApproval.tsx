import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { tenantService } from '../../services/tenantService'
import RequireRole from '../../components/common/RequireRole'
import { useConfirmDialog } from '../../contexts/ConfirmDialogContext'

export default function TenantApproval() {
  const queryClient = useQueryClient()
  const confirm = useConfirmDialog()

  const { data: pendingTenants, isLoading } = useQuery({
    queryKey: ['pendingTenants'],
    queryFn: () => tenantService.getPendingApproval()
  })

  const approveMutation = useMutation({
    mutationFn: (id: string) => tenantService.approveTenant(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['pendingTenants'] })
      queryClient.invalidateQueries({ queryKey: ['tenants'] })
    }
  })

  const rejectMutation = useMutation({
    mutationFn: (id: string) => tenantService.rejectTenant(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['pendingTenants'] })
      queryClient.invalidateQueries({ queryKey: ['tenants'] })
    }
  })

  return (
    <RequireRole roles={['SUPER_ADMIN']}>
      <div className="px-4 py-6 sm:px-0">
        <h2 className="text-2xl font-bold mb-6">Pending Tenant Approvals</h2>

        {isLoading && (
          <div className="text-center py-12">
            <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
          </div>
        )}

        {pendingTenants && pendingTenants.length === 0 && (
          <div className="bg-white rounded-lg shadow p-12 text-center">
            <p className="text-gray-500">No pending approvals</p>
          </div>
        )}

        {pendingTenants && pendingTenants.length > 0 && (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {pendingTenants.map((tenant) => (
              <div key={tenant.id} className="bg-white rounded-lg shadow p-6">
                <h3 className="text-lg font-semibold text-gray-900 mb-2">{tenant.name}</h3>
                <div className="space-y-2 text-sm text-gray-600 mb-4">
                  <p><strong>Domain:</strong> {tenant.domain || 'N/A'}</p>
                  <p><strong>Email:</strong> {tenant.contactEmail}</p>
                  <p><strong>Phone:</strong> {tenant.contactPhone || 'N/A'}</p>
                  <p><strong>Created:</strong> {new Date(tenant.createdAt).toLocaleDateString()}</p>
                </div>
                <div className="flex space-x-2">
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
                    className="flex-1 bg-green-600 text-white px-4 py-2 rounded-md hover:bg-green-700"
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
                    className="flex-1 bg-red-600 text-white px-4 py-2 rounded-md hover:bg-red-700"
                  >
                    Reject
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </RequireRole>
  )
}

