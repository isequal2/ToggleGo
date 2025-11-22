import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import { ingestService, FileInfo } from '../../services/ingestService'
import FileTable from '../../components/files/FileTable'
import FileFilters from '../../components/files/FileFilters'
import FileDetailModal from '../../components/files/FileDetailModal'
import FileUploadModal from '../../components/files/FileUploadModal'
import TransformDialog from '../../components/files/TransformDialog'
import Pagination from '../../components/common/Pagination'

export default function FilesList() {
  const queryClient = useQueryClient()
  const navigate = useNavigate()
  const [page, setPage] = useState(0)
  const [size] = useState(20)
  const [statusFilter, setStatusFilter] = useState<string>('')
  const [fileNameFilter, setFileNameFilter] = useState<string>('')
  const [selectedFile, setSelectedFile] = useState<FileInfo | null>(null)
  const [showDetailModal, setShowDetailModal] = useState(false)
  const [showUploadModal, setShowUploadModal] = useState(false)
  const [showTransformDialog, setShowTransformDialog] = useState(false)
  const [fileToTransform, setFileToTransform] = useState<FileInfo | null>(null)

  const { data, isLoading, error } = useQuery({
    queryKey: ['files', page, size, statusFilter, fileNameFilter],
    queryFn: () => ingestService.listFiles(page, size, statusFilter, fileNameFilter)
  })

  const deleteMutation = useMutation({
    mutationFn: (fileId: string) => ingestService.deleteFile(fileId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['files'] })
    }
  })

  const handleDelete = (fileId: string) => {
    deleteMutation.mutate(fileId)
  }

  const handleViewDetails = (file: FileInfo) => {
    setSelectedFile(file)
    setShowDetailModal(true)
  }

  const handleUploadSuccess = () => {
    queryClient.invalidateQueries({ queryKey: ['files'] })
  }

  const handleTransform = (file: FileInfo) => {
    setFileToTransform(file)
    setShowTransformDialog(true)
  }

  const handleTransformSuccess = () => {
    queryClient.invalidateQueries({ queryKey: ['files'] })
  }

  const handleViewTransformed = (fileId: string) => {
    navigate(`/admin/files/${fileId}/transformed`)
  }

  return (
    <div className="px-4 py-6 sm:px-0">
      <div className="flex justify-between items-center mb-6">
        <h2 className="text-2xl font-bold">Files</h2>
        <button
          onClick={() => setShowUploadModal(true)}
          className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 flex items-center space-x-2"
        >
          <svg className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
          </svg>
          <span>Upload File</span>
        </button>
      </div>

      <FileFilters
        statusFilter={statusFilter}
        fileNameFilter={fileNameFilter}
        onStatusChange={setStatusFilter}
        onFileNameChange={setFileNameFilter}
        onReset={() => {
          setStatusFilter('')
          setFileNameFilter('')
          setPage(0)
        }}
      />

      {isLoading && (
        <div className="text-center py-12">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
          <p className="mt-4 text-gray-600">Loading files...</p>
        </div>
      )}

      {error && (
        <div className="bg-red-50 border border-red-200 rounded-md p-4 mb-4">
          <p className="text-red-700">Failed to load files. Please try again.</p>
        </div>
      )}

      {data && (
        <>
          <FileTable
            files={data.content}
            onViewDetails={handleViewDetails}
            onDelete={handleDelete}
            onDownload={(fileId) => ingestService.downloadFile(fileId)}
            onTransform={handleTransform}
            onViewTransformed={handleViewTransformed}
          />
          
          <Pagination
            currentPage={page}
            totalPages={data.totalPages}
            totalElements={data.totalElements}
            pageSize={size}
            onPageChange={setPage}
          />
        </>
      )}

      {showDetailModal && selectedFile && (
        <FileDetailModal
          fileId={selectedFile.fileId}
          onClose={() => {
            setShowDetailModal(false)
            setSelectedFile(null)
          }}
        />
      )}

      <FileUploadModal
        isOpen={showUploadModal}
        onClose={() => setShowUploadModal(false)}
        onSuccess={handleUploadSuccess}
      />

      {showTransformDialog && fileToTransform && (
        <TransformDialog
          isOpen={showTransformDialog}
          onClose={() => {
            setShowTransformDialog(false)
            setFileToTransform(null)
          }}
          fileId={fileToTransform.fileId}
          fileName={fileToTransform.fileName}
          onSuccess={handleTransformSuccess}
        />
      )}
    </div>
  )
}

