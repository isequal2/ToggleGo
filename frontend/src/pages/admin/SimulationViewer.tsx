import { useState, useEffect, useMemo } from 'react'
import { useMutation, useQuery } from '@tanstack/react-query'
import { transformService } from '../../services/transformService'
import { ingestService } from '../../services/ingestService'

export default function TransformViewer() {
  const [selectedFileId, setSelectedFileId] = useState('')
  const [fileId, setFileId] = useState('')
  const [storagePath, setStoragePath] = useState('')
  const [bankId, setBankId] = useState('')
  const [preview, setPreview] = useState('')
  const [searchQuery, setSearchQuery] = useState('')
  const [page, setPage] = useState(0)
  const [size] = useState(100) // Get more files for dropdown
  
  // Fetch list of uploaded files with pagination and search
  const { data: filesResponse, isLoading: filesLoading } = useQuery({
    queryKey: ['uploadedFiles', page, size, searchQuery],
    queryFn: () => ingestService.listFiles(page, size, undefined, searchQuery || undefined)
  })
  
  // Extract files from PageResponse
  const files = filesResponse?.content || []
  
  // Filter files by search query (client-side filtering for dropdown)
  const filteredFiles = useMemo(() => {
    if (!searchQuery) return files
    const query = searchQuery.toLowerCase()
    return files.filter(file => 
      file.fileName.toLowerCase().includes(query) || 
      file.fileId.toLowerCase().includes(query)
    )
  }, [files, searchQuery])
  
  // Auto-fill file ID and storage path when a file is selected
  useEffect(() => {
    if (selectedFileId && files) {
      const file = files.find(f => f.fileId === selectedFileId)
      if (file) {
        setFileId(file.fileId)
        setStoragePath(file.storagePath)
      }
    }
  }, [selectedFileId, files])
  
  const simulateMutation = useMutation({
    mutationFn: (data: { fileId: string; storagePath: string; bankId: string }) =>
      transformService.simulate(data.fileId, data.storagePath, data.bankId),
    onSuccess: (data) => {
      if (data.success) {
        setPreview(data.preview || 'No preview available')
      } else {
        setPreview(`Error: ${data.error || 'Transformation failed'}`)
      }
    },
    onError: (error: any) => {
      const errorMessage = error.response?.data?.error || error.message || 'Failed to simulate transformation'
      setPreview(`Error: ${errorMessage}`)
    }
  })
  
  const handleSimulate = (e: React.FormEvent) => {
    e.preventDefault()
    if (!fileId || !storagePath || !bankId) {
      alert('Please fill in all fields')
      return
    }
    simulateMutation.mutate({ fileId, storagePath, bankId })
  }
  
  return (
    <div className="px-4 py-6 sm:px-0">
      <div className="border-4 border-dashed border-gray-200 rounded-lg p-8">
        <h2 className="text-2xl font-bold mb-6">Transform</h2>
        
        <form onSubmit={handleSimulate} className="space-y-4 mb-6">
          <div className="mb-4 p-4 bg-blue-50 rounded-md">
            <h3 className="text-sm font-semibold text-blue-900 mb-2">Select an Uploaded File</h3>
            {filesLoading ? (
              <p className="text-sm text-gray-600">Loading files...</p>
            ) : (
              <div className="space-y-3">
                {/* Search input for file name */}
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    Search by File Name
                  </label>
                  <input
                    type="text"
                    value={searchQuery}
                    onChange={(e) => {
                      setSearchQuery(e.target.value)
                      setSelectedFileId('') // Clear selection when searching
                      setPage(0) // Reset to first page
                    }}
                    placeholder="Type to search files by name..."
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
                  />
                </div>
                
                {/* File selection dropdown */}
                {filteredFiles && filteredFiles.length > 0 ? (
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">
                      Select File
                    </label>
                    <select
                      value={selectedFileId}
                      onChange={(e) => setSelectedFileId(e.target.value)}
                      className="w-full px-3 py-2 border border-gray-300 rounded-md bg-white focus:ring-blue-500 focus:border-blue-500"
                    >
                      <option value="">-- Select a file --</option>
                      {filteredFiles.map((file) => (
                        <option key={file.fileId} value={file.fileId}>
                          {file.fileName} (ID: {file.fileId.substring(0, 8)}...)
                        </option>
                      ))}
                    </select>
                    {filesResponse && filesResponse.totalElements > filteredFiles.length && (
                      <p className="text-xs text-gray-500 mt-1">
                        Showing {filteredFiles.length} of {filesResponse.totalElements} files
                      </p>
                    )}
                  </div>
                ) : searchQuery ? (
                  <p className="text-sm text-gray-600">No files found matching "{searchQuery}"</p>
                ) : (
                  <p className="text-sm text-gray-600">No files uploaded yet. Upload a file first.</p>
                )}
              </div>
            )}
          </div>
          
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                File ID
              </label>
              <input
                type="text"
                value={fileId}
                onChange={(e) => setFileId(e.target.value)}
                placeholder="Auto-filled when file selected"
                className="w-full px-3 py-2 border border-gray-300 rounded-md bg-gray-50"
                readOnly
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Storage Path
              </label>
              <input
                type="text"
                value={storagePath}
                onChange={(e) => setStoragePath(e.target.value)}
                placeholder="Auto-filled when file selected"
                className="w-full px-3 py-2 border border-gray-300 rounded-md bg-gray-50"
                readOnly
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Bank ID
              </label>
              <input
                type="text"
                value={bankId}
                onChange={(e) => setBankId(e.target.value)}
                placeholder="e.g., bank-a"
                className="w-full px-3 py-2 border border-gray-300 rounded-md"
              />
            </div>
          </div>
          
          <button
            type="submit"
            disabled={simulateMutation.isPending || !fileId || !storagePath || !bankId}
            className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50"
          >
            {simulateMutation.isPending ? 'Transforming...' : 'Transform'}
          </button>
        </form>
        
        {simulateMutation.isError && (
          <div className="mt-6 p-4 bg-red-50 border border-red-200 rounded-md">
            <h3 className="text-lg font-semibold text-red-800 mb-2">Error</h3>
            <p className="text-sm text-red-700">
              {simulateMutation.error?.response?.data?.error || 
               simulateMutation.error?.message || 
               'Failed to simulate transformation'}
            </p>
          </div>
        )}
        
        {preview && !preview.startsWith('Error:') && (
          <div className="mt-6">
            <h3 className="text-lg font-semibold mb-2">Transformation Preview</h3>
            <div className="p-4 bg-green-50 border border-green-200 rounded-md mb-2">
              <p className="text-sm text-green-800">✅ Transformation successful!</p>
            </div>
            <pre className="p-4 bg-gray-100 rounded-md overflow-auto text-sm border border-gray-300">
              {preview}
            </pre>
          </div>
        )}
        
        {preview && preview.startsWith('Error:') && (
          <div className="mt-6 p-4 bg-red-50 border border-red-200 rounded-md">
            <h3 className="text-lg font-semibold text-red-800 mb-2">Transformation Failed</h3>
            <p className="text-sm text-red-700">{preview}</p>
            <p className="text-xs text-red-600 mt-2">
              💡 Make sure you have created a mapping for the bank ID you specified.
            </p>
          </div>
        )}
      </div>
    </div>
  )
}

