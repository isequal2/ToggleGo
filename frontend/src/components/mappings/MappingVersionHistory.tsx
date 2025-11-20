import { useQuery } from '@tanstack/react-query'
import { mappingService } from '../../services/mappingService'

interface MappingVersionHistoryProps {
  bankId: string
  onClose: () => void
  onView?: (bankId: string, version: number) => void
}

export default function MappingVersionHistory({ bankId, onClose, onView }: MappingVersionHistoryProps) {
  const { data: versions, isLoading } = useQuery({
    queryKey: ['mappingVersions', bankId],
    queryFn: () => mappingService.getMappings(bankId)
  })

  return (
    <div className="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
      <div className="relative top-20 mx-auto p-5 border w-11/12 md:w-3/4 lg:w-1/2 shadow-lg rounded-md bg-white">
        <div className="flex justify-between items-center mb-4">
          <h3 className="text-lg font-bold text-gray-900">Version History - {bankId}</h3>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600"
          >
            <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        {isLoading && (
          <div className="text-center py-8">
            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto"></div>
          </div>
        )}

        {versions && (
          <div className="space-y-3">
            {versions.map((version: any) => (
              <div
                key={version.version}
                className="p-4 border border-gray-200 rounded-md flex justify-between items-center"
              >
                <div>
                  <span className="font-medium">Version {version.version}</span>
                  <span className={`ml-3 px-2 py-1 text-xs rounded-full ${
                    version.isActive 
                      ? 'bg-green-100 text-green-800' 
                      : 'bg-gray-100 text-gray-800'
                  }`}>
                    {version.isActive ? 'Active' : 'Inactive'}
                  </span>
                </div>
                {onView ? (
                  <button
                    onClick={() => {
                      onView(bankId, version.version)
                      onClose()
                    }}
                    className="text-blue-600 hover:text-blue-700 text-sm"
                  >
                    View Details
                  </button>
                ) : (
                  <span className="text-gray-400 text-sm">View not available</span>
                )}
              </div>
            ))}
          </div>
        )}

        <div className="mt-6 flex justify-end">
          <button
            onClick={onClose}
            className="px-4 py-2 bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200"
          >
            Close
          </button>
        </div>
      </div>
    </div>
  )
}

