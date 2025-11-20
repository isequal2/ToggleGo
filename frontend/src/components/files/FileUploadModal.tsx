import { useState } from 'react'
import { useMutation } from '@tanstack/react-query'
import { ingestService } from '../../services/ingestService'
import Modal from '../common/Modal'

interface FileUploadModalProps {
  isOpen: boolean
  onClose: () => void
  onSuccess?: () => void
}

export default function FileUploadModal({ isOpen, onClose, onSuccess }: FileUploadModalProps) {
  const [file, setFile] = useState<File | null>(null)
  const [uploadStatus, setUploadStatus] = useState<string>('')
  
  const uploadMutation = useMutation({
    mutationFn: (file: File) => ingestService.uploadFile(file),
    onSuccess: (data) => {
      if (data.status === 'DUPLICATE') {
        setUploadStatus(`⚠️ This file has already been uploaded. File ID: ${data.fileId || 'N/A'}`)
      } else {
        setUploadStatus(`✅ File uploaded successfully! File ID: ${data.fileId}`)
        // Reset form after a short delay
        setTimeout(() => {
          setFile(null)
          setUploadStatus('')
          onSuccess?.()
          onClose()
        }, 2000)
      }
    },
    onError: (error: any) => {
      let errorMessage = 'Upload failed'
      if (error.response?.status === 409) {
        errorMessage = '⚠️ This file has already been uploaded (duplicate detected)'
      } else if (error.response?.data?.status === 'DUPLICATE') {
        errorMessage = '⚠️ This file has already been uploaded'
      } else if (error.response?.status === 500) {
        errorMessage = '❌ Server error occurred. Please try again.'
      } else {
        errorMessage = `Upload failed: ${error.message || 'Unknown error'}`
      }
      setUploadStatus(errorMessage)
    }
  })
  
  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault()
    if (!file) {
      alert('Please select a file')
      return
    }
    uploadMutation.mutate(file)
  }

  const handleClose = () => {
    setFile(null)
    setUploadStatus('')
    onClose()
  }

  const formatFileSize = (bytes: number) => {
    if (bytes < 1024) return bytes + ' B'
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB'
    return (bytes / (1024 * 1024)).toFixed(2) + ' MB'
  }
  
  return (
    <Modal
      isOpen={isOpen}
      onClose={handleClose}
      title="Upload Payment File"
      size="md"
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">
            Select File (PAIN.001 XML)
          </label>
          <div className="mt-1 flex justify-center px-6 pt-5 pb-6 border-2 border-gray-300 border-dashed rounded-md hover:border-blue-400 transition-colors">
            <div className="space-y-1 text-center">
              <svg
                className="mx-auto h-12 w-12 text-gray-400"
                stroke="currentColor"
                fill="none"
                viewBox="0 0 48 48"
                aria-hidden="true"
              >
                <path
                  d="M28 8H12a4 4 0 00-4 4v20m32-12v8m0 0v8a4 4 0 01-4 4H12a4 4 0 01-4-4v-4m32-4l-3.172-3.172a4 4 0 00-5.656 0L28 28M8 32l9.172-9.172a4 4 0 015.656 0L28 28m0 0l4 4m4-24h8m-4-4v8m-12 4h.02"
                  strokeWidth={2}
                  strokeLinecap="round"
                  strokeLinejoin="round"
                />
              </svg>
              <div className="flex text-sm text-gray-600">
                <label
                  htmlFor="file-upload"
                  className="relative cursor-pointer bg-white rounded-md font-medium text-blue-600 hover:text-blue-500 focus-within:outline-none focus-within:ring-2 focus-within:ring-offset-2 focus-within:ring-blue-500"
                >
                  <span>Upload a file</span>
                  <input
                    id="file-upload"
                    name="file-upload"
                    type="file"
                    accept=".xml,application/xml"
                    className="sr-only"
                    onChange={(e) => setFile(e.target.files?.[0] || null)}
                  />
                </label>
                <p className="pl-1">or drag and drop</p>
              </div>
              <p className="text-xs text-gray-500">XML files only</p>
            </div>
          </div>
        </div>
        
        {file && (
          <div className="bg-blue-50 border border-blue-200 rounded-md p-3">
            <div className="flex items-center justify-between">
              <div className="flex items-center space-x-2">
                <svg className="h-5 w-5 text-blue-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                </svg>
                <div>
                  <p className="text-sm font-medium text-gray-900">{file.name}</p>
                  <p className="text-xs text-gray-500">{formatFileSize(file.size)}</p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => setFile(null)}
                className="text-gray-400 hover:text-gray-600"
              >
                <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                </svg>
              </button>
            </div>
          </div>
        )}
        
        {uploadStatus && (
          <div className={`p-4 rounded-md ${
            uploadStatus.includes('successfully') || uploadStatus.startsWith('✅')
              ? 'bg-green-100 text-green-800' 
              : uploadStatus.includes('already been uploaded') || uploadStatus.startsWith('⚠️')
              ? 'bg-yellow-100 text-yellow-800'
              : 'bg-red-100 text-red-800'
          }`}>
            <p className="text-sm">{uploadStatus}</p>
          </div>
        )}

        <div className="flex justify-end space-x-3 pt-4 border-t border-gray-200">
          <button
            type="button"
            onClick={handleClose}
            className="px-4 py-2 text-gray-700 bg-gray-100 rounded-md hover:bg-gray-200"
          >
            Cancel
          </button>
          <button
            type="submit"
            disabled={uploadMutation.isPending || !file}
            className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50"
          >
            {uploadMutation.isPending ? 'Uploading...' : 'Upload File'}
          </button>
        </div>
      </form>
    </Modal>
  )
}

