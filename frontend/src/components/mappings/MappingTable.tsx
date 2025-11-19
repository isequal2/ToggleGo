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
  onActivate: (bankId: string, version: number) => void
  onDeactivate: (bankId: string, version: number) => void
  onDelete: (bankId: string, version: number) => void
}

export default function MappingTable({
  mappings,
  onViewVersions,
  onActivate,
  onDeactivate,
  onDelete
}: MappingTableProps) {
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
    <div className="bg-white shadow overflow-hidden sm:rounded-md">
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
                <button
                  onClick={() => onViewVersions(mapping.bankId)}
                  className="text-blue-600 hover:text-blue-900 mr-4"
                >
                  Versions
                </button>
                {mapping.isActive ? (
                  <button
                    onClick={() => onDeactivate(mapping.bankId, mapping.version)}
                    className="text-yellow-600 hover:text-yellow-900 mr-4"
                  >
                    Deactivate
                  </button>
                ) : (
                  <button
                    onClick={() => onActivate(mapping.bankId, mapping.version)}
                    className="text-green-600 hover:text-green-900 mr-4"
                  >
                    Activate
                  </button>
                )}
                <button
                  onClick={() => onDelete(mapping.bankId, mapping.version)}
                  className="text-red-600 hover:text-red-900"
                >
                  Delete
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

