import { useState } from 'react'
import { useMutation } from '@tanstack/react-query'
import { ingestService } from '../../services/ingestService'

export default function FileUpload() {
  const [file, setFile] = useState<File | null>(null)
  const [uploadStatus, setUploadStatus] = useState<string>('')
  
  const uploadMutation = useMutation({
    mutationFn: (file: File) => ingestService.uploadFile(file),
    onSuccess: (data) => {
      if (data.status === 'DUPLICATE') {
        setUploadStatus(`⚠️ This file has already been uploaded. File ID: ${data.fileId || 'N/A'}`)
      } else {
        setUploadStatus(`✅ File uploaded successfully! File ID: ${data.fileId}`)
      }
      setFile(null)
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
  
  return (
    <div className="px-4 py-6 sm:px-0">
      <div className="border-4 border-dashed border-gray-200 rounded-lg p-8">
        <h2 className="text-2xl font-bold mb-6">Upload Payment File</h2>
        
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Select File (PAIN.001 XML)
            </label>
            <input
              type="file"
              accept=".xml,application/xml"
              onChange={(e) => setFile(e.target.files?.[0] || null)}
              className="w-full px-3 py-2 border border-gray-300 rounded-md"
            />
          </div>
          
          {file && (
            <div className="text-sm text-gray-600">
              Selected: {file.name} ({(file.size / 1024).toFixed(2)} KB)
            </div>
          )}
          
          <button
            type="submit"
            disabled={uploadMutation.isPending || !file}
            className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50"
          >
            {uploadMutation.isPending ? 'Uploading...' : 'Upload File'}
          </button>
        </form>
        
        {uploadStatus && (
          <div className={`mt-4 p-4 rounded-md ${
            uploadStatus.includes('successfully') || uploadStatus.startsWith('✅')
              ? 'bg-green-100 text-green-800' 
              : uploadStatus.includes('already been uploaded') || uploadStatus.startsWith('⚠️')
              ? 'bg-yellow-100 text-yellow-800'
              : 'bg-red-100 text-red-800'
          }`}>
            {uploadStatus}
          </div>
        )}
      </div>
    </div>
  )
}

