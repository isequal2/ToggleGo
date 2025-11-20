import ActionsDropdown from '../common/ActionsDropdown'
import { useConfirmDialog } from '../../contexts/ConfirmDialogContext'

interface Mapping {
  id: string
  bankId: string
  version: number
  isActive: boolean
  createdAt: string
}

interface MappingTableProps {
  mappings: Mapping[]
  onViewVersions: (bankId: string) => void
  onView: (bankId: string, version: number) => void
  onEdit: (bankId: string, version: number) => void
  onActivate: (bankId: string, version: number) => void
  onDeactivate: (bankId: string, version: number) => void
  onDelete: (bankId: string, version: number) => void
}

export default function MappingTable({
  mappings,
  onViewVersions,
  onView,
  onEdit,
  onActivate,
  onDeactivate,
  onDelete
}: MappingTableProps) {
  const confirm = useConfirmDialog()
  const formatDate = (dateString: string) => {
    const date = new Date(dateString)
    return date.toLocaleDateString('en-US', { 
      year: 'numeric', 
      month: 'short', 
      day: 'numeric'
    })
  }

  if (mappings.length === 0) {
    return (
      <div className="bg-white rounded-lg shadow p-12 text-center">
        <p className="text-gray-500">No mappings found</p>
      </div>
    )
  }

  return (
    <div className="bg-white shadow sm:rounded-md overflow-visible">
      <table className="min-w-full divide-y divide-gray-200">
        <thead className="bg-gray-50">
          <tr>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              Bank ID
            </th>
            <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              Version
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
          {mappings.map((mapping) => (
            <tr key={`${mapping.bankId}-${mapping.version}`} className="hover:bg-gray-50">
              <td className="px-6 py-4 whitespace-nowrap">
                <div className="text-sm font-medium text-gray-900">{mapping.bankId}</div>
              </td>
              <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                v{mapping.version}
              </td>
              <td className="px-6 py-4 whitespace-nowrap">
                <span className={`px-2 inline-flex text-xs leading-5 font-semibold rounded-full ${
                  mapping.isActive 
                    ? 'bg-green-100 text-green-800' 
                    : 'bg-gray-100 text-gray-800'
                }`}>
                  {mapping.isActive ? 'Active' : 'Inactive'}
                </span>
              </td>
              <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                {formatDate(mapping.createdAt)}
              </td>
              <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                <ActionsDropdown
                  actions={[
                    {
                      label: 'View',
                      onClick: () => onView(mapping.bankId, mapping.version),
                      variant: 'info',
                      icon: (
                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                        </svg>
                      )
                    },
                    {
                      label: 'Edit',
                      onClick: () => onEdit(mapping.bankId, mapping.version),
                      variant: 'default',
                      icon: (
                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                        </svg>
                      )
                    },
                    {
                      label: 'View Versions',
                      onClick: () => onViewVersions(mapping.bankId),
                      variant: 'default',
                      icon: (
                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                      )
                    },
                    mapping.isActive
                      ? {
                          label: 'Deactivate',
                          onClick: async () => {
                            const confirmed = await confirm({
                              title: 'Deactivate Mapping',
                              message: `Deactivate ${mapping.bankId} version ${mapping.version}?`,
                              confirmLabel: 'Deactivate',
                              variant: 'warning'
                            })
                            if (confirmed) {
                              onDeactivate(mapping.bankId, mapping.version)
                            }
                          },
                          variant: 'warning',
                          icon: (
                            <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636" />
                            </svg>
                          )
                        }
                      : {
                          label: 'Activate',
                          onClick: () => onActivate(mapping.bankId, mapping.version),
                          variant: 'success',
                          icon: (
                            <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                            </svg>
                          )
                        },
                    {
                      label: 'Delete',
                      onClick: async () => {
                        const confirmed = await confirm({
                          title: 'Delete Mapping Version',
                          message: `Delete ${mapping.bankId} version ${mapping.version}? This cannot be undone.`,
                          confirmLabel: 'Delete',
                          variant: 'danger'
                        })
                        if (confirmed) {
                          onDelete(mapping.bankId, mapping.version)
                        }
                      },
                      variant: 'danger',
                      icon: (
                        <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                        </svg>
                      )
                    }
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

