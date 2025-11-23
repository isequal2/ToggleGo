import { useState } from 'react'
import { formatRole } from '../../utils/roleFormatter'

interface TenantApprovalModalProps {
  tenant: {
    id: string
    name: string
    domain?: string
    contactEmail: string
    user?: {
      id: string
      email: string
      firstName?: string
      lastName?: string
    }
  }
  onApprove: (roles: string[]) => void
  onCancel: () => void
}

const availableRoles = ['ADMIN', 'OPERATOR', 'VIEWER', 'BILLING_MANAGER']

export default function TenantApprovalModal({ tenant, onApprove, onCancel }: TenantApprovalModalProps) {
  const [selectedRoles, setSelectedRoles] = useState<string[]>(['ADMIN']) // Default to ADMIN

  const handleApprove = () => {
    if (selectedRoles.length === 0) {
      alert('Please select at least one role')
      return
    }
    onApprove(selectedRoles)
  }

  return (
    <div className="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
      <div className="relative top-20 mx-auto p-5 border w-11/12 md:w-3/4 lg:w-1/2 shadow-lg rounded-md bg-white">
        <h3 className="text-lg font-bold text-gray-900 mb-4">Approve Tenant</h3>
        
        <div className="space-y-4 mb-6">
          <div>
            <p className="text-sm font-medium text-gray-700">Company Name</p>
            <p className="text-sm text-gray-900">{tenant.name}</p>
          </div>
          
          {tenant.domain && (
            <div>
              <p className="text-sm font-medium text-gray-700">Domain</p>
              <p className="text-sm text-gray-900">{tenant.domain}</p>
            </div>
          )}
          
          {tenant.user && (
            <div className="border-t pt-4">
              <p className="text-sm font-medium text-gray-700 mb-2">User Information</p>
              <div className="space-y-1">
                <p className="text-sm text-gray-900">
                  <strong>Name:</strong> {tenant.user.firstName} {tenant.user.lastName}
                </p>
                <p className="text-sm text-gray-900">
                  <strong>Email:</strong> {tenant.user.email}
                </p>
              </div>
            </div>
          )}
          
          <div className="border-t pt-4">
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Assign Roles *
            </label>
            <div className="space-y-2">
              {availableRoles.map((role) => (
                <label key={role} className="flex items-center">
                  <input
                    type="checkbox"
                    checked={selectedRoles.includes(role)}
                    onChange={(e) => {
                      if (e.target.checked) {
                        setSelectedRoles([...selectedRoles, role])
                      } else {
                        setSelectedRoles(selectedRoles.filter(r => r !== role))
                      }
                    }}
                    className="mr-2"
                  />
                  <span className="text-sm text-gray-700">{formatRole(role)}</span>
                </label>
              ))}
            </div>
            <p className="mt-2 text-xs text-gray-500">
              Selected roles will be assigned to the user upon approval
            </p>
          </div>
        </div>

        <div className="flex justify-end space-x-4">
          <button
            onClick={onCancel}
            className="px-4 py-2 bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200"
          >
            Cancel
          </button>
          <button
            onClick={handleApprove}
            className="px-4 py-2 bg-green-600 text-white rounded-md hover:bg-green-700"
          >
            Approve
          </button>
        </div>
      </div>
    </div>
  )
}

