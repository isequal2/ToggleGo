import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { ingestService } from '../../services/ingestService'
import { transformService } from '../../services/transformService'

export default function ViewTransformedFile() {
  const { fileId } = useParams<{ fileId: string }>()
  const navigate = useNavigate()
  const [transformedContent, setTransformedContent] = useState<string>('')

  const { data: file, isLoading: isLoadingFile } = useQuery({
    queryKey: ['file', fileId],
    queryFn: () => fileId ? ingestService.getFile(fileId) : null,
    enabled: !!fileId
  })

  const { data: content, isLoading: isLoadingContent, error } = useQuery({
    queryKey: ['transformedFile', fileId],
    queryFn: () => fileId ? transformService.getTransformedFile(fileId) : '',
    enabled: !!fileId && file?.status === 'TRANSFORMED'
  })

  useEffect(() => {
    if (content) {
      setTransformedContent(content)
    }
  }, [content])

  const handleDownload = () => {
    if (!fileId) return
    const blob = new Blob([transformedContent], { type: 'application/xml' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `transformed_${file?.fileName || fileId}.xml`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  }

  if (isLoadingFile || isLoadingContent) {
    return (
      <div className="px-4 py-6 sm:px-0">
        <div className="text-center py-12">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
          <p className="mt-4 text-gray-600">Loading transformed file...</p>
        </div>
      </div>
    )
  }

  if (error || !file) {
    return (
      <div className="px-4 py-6 sm:px-0">
        <div className="bg-red-50 border border-red-200 rounded-md p-4">
          <p className="text-red-700">Failed to load transformed file. Please try again.</p>
          <button
            onClick={() => navigate('/admin/files')}
            className="mt-4 text-sm text-red-600 hover:text-red-800 underline"
          >
            Back to Files
          </button>
        </div>
      </div>
    )
  }

  if (file.status !== 'TRANSFORMED') {
    return (
      <div className="px-4 py-6 sm:px-0">
        <div className="bg-yellow-50 border border-yellow-200 rounded-md p-4">
          <p className="text-yellow-700">This file has not been transformed yet.</p>
          <button
            onClick={() => navigate('/admin/files')}
            className="mt-4 text-sm text-yellow-600 hover:text-yellow-800 underline"
          >
            Back to Files
          </button>
        </div>
      </div>
    )
  }

  return (
    <div className="px-4 py-6 sm:px-0">
      <div className="mb-6">
        <button
          onClick={() => navigate('/admin/files')}
          className="text-sm text-gray-600 hover:text-gray-800 mb-4 flex items-center"
        >
          <svg className="w-4 h-4 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
          </svg>
          Back to Files
        </button>
        <div className="flex justify-between items-center">
          <div>
            <h2 className="text-2xl font-bold">Transformed File</h2>
            <p className="text-sm text-gray-600 mt-1">
              Original: {file.fileName}
            </p>
          </div>
          <button
            onClick={handleDownload}
            className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 flex items-center space-x-2"
          >
            <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
            </svg>
            <span>Download</span>
          </button>
        </div>
      </div>

      <div className="bg-white shadow sm:rounded-md">
        <div className="px-6 py-4 border-b border-gray-200">
          <h3 className="text-lg font-medium text-gray-900">Transformed XML Content</h3>
          <p className="text-sm text-gray-500 mt-1">
            File ID: {file.fileId} | Created: {new Date(file.createdAt).toLocaleString()}
          </p>
        </div>
        <div className="p-6">
          {transformedContent ? (
            <pre className="bg-gray-50 border border-gray-200 rounded-md p-4 overflow-x-auto text-sm">
              <code className="text-gray-800">{transformedContent}</code>
            </pre>
          ) : (
            <div className="text-center py-12">
              <p className="text-gray-500">No transformed content available</p>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}

