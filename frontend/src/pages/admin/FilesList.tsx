import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { ingestService, FileInfo } from '../../services/ingestService'
import FileTable from '../../components/files/FileTable'
import FileFilters from '../../components/files/FileFilters'
import FileDetailModal from '../../components/files/FileDetailModal'
import Pagination from '../../components/common/Pagination'

export default function FilesList() {
  const queryClient = useQueryClient()
  const [page, setPage] = useState(0)
  const [size] = useState(20)
  const [statusFilter, setStatusFilter] = useState<string>('')
  const [fileNameFilter, setFileNameFilter] = useState<string>('')
  const [selectedFile, setSelectedFile] = useState<FileInfo | null>(null)
  const [showDetailModal, setShowDetailModal] = useState(false)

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
    if (confirm('Are you sure you want to delete this file?')) {
      deleteMutation.mutate(fileId)
    }
  }

  const handleViewDetails = (file: FileInfo) => {
    setSelectedFile(file)
    setShowDetailModal(true)
  }

  return (
    <div className="px-4 py-6 sm:px-0">
      <div className="flex justify-between items-center mb-6">
        <h2 className="text-2xl font-bold">Files</h2>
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
    </div>
  )
}

