import { useQuery } from '@tanstack/react-query'
import { ingestService } from '../../services/ingestService'

interface FileDetailModalProps {
  fileId: string
  onClose: () => void
}

export default function FileDetailModal({ fileId, onClose }: FileDetailModalProps) {
  const { data: file, isLoading } = useQuery({
    queryKey: ['file', fileId],
    queryFn: () => ingestService.getFile(fileId)
  })

  return (
    <div className="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
      <div className="relative top-20 mx-auto p-5 border w-11/12 md:w-3/4 lg:w-1/2 shadow-lg rounded-md bg-white">
        <div className="flex justify-between items-center mb-4">
          <h3 className="text-lg font-bold text-gray-900">File Details</h3>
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

        {file && (
          <div className="space-y-4">
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700">File ID</label>
                <p className="mt-1 text-sm text-gray-900">{file.fileId}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">File Name</label>
                <p className="mt-1 text-sm text-gray-900">{file.fileName}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">Status</label>
                <span className={`mt-1 inline-flex px-2 py-1 text-xs font-semibold rounded-full ${
                  file.status === 'UPLOADED' ? 'bg-blue-100 text-blue-800' :
                  file.status === 'PROCESSING' ? 'bg-yellow-100 text-yellow-800' :
                  file.status === 'TRANSFORMED' ? 'bg-green-100 text-green-800' :
                  file.status === 'FAILED' ? 'bg-red-100 text-red-800' :
                  'bg-gray-100 text-gray-800'
                }`}>
                  {file.status}
                </span>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">Size</label>
                <p className="mt-1 text-sm text-gray-900">
                  {file.fileSize < 1024 
                    ? file.fileSize + ' B'
                    : file.fileSize < 1024 * 1024
                    ? (file.fileSize / 1024).toFixed(1) + ' KB'
                    : (file.fileSize / (1024 * 1024)).toFixed(1) + ' MB'}
                </p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">Content Type</label>
                <p className="mt-1 text-sm text-gray-900">{file.contentType}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">File Hash</label>
                <p className="mt-1 text-sm text-gray-900 font-mono text-xs break-all">{file.fileHash}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">Storage Path</label>
                <p className="mt-1 text-sm text-gray-900 font-mono text-xs break-all">{file.storagePath}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">Created At</label>
                <p className="mt-1 text-sm text-gray-900">
                  {new Date(file.createdAt).toLocaleString()}
                </p>
              </div>
            </div>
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

