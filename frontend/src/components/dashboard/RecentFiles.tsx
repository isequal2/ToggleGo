import { Link } from 'react-router-dom'
import { FileInfo } from '../../services/ingestService'

interface RecentFilesProps {
  files: FileInfo[]
}

export default function RecentFiles({ files }: RecentFilesProps) {
  const formatDate = (dateString: string) => {
    const date = new Date(dateString)
    return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' })
  }

  const formatSize = (bytes: number) => {
    if (bytes < 1024) return bytes + ' B'
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
    return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
  }

  return (
    <div className="bg-white rounded-lg shadow p-6">
      <div className="flex justify-between items-center mb-4">
        <h3 className="text-lg font-semibold text-gray-900">Recent Files</h3>
        <Link to="/admin/files" className="text-sm text-blue-600 hover:text-blue-700">
          View all
        </Link>
      </div>
      <div className="space-y-3">
        {files.length === 0 ? (
          <p className="text-gray-500 text-center py-4">No files uploaded yet</p>
        ) : (
          files.slice(0, 5).map((file) => (
            <div key={file.fileId} className="flex items-center justify-between py-2 border-b border-gray-100 last:border-0">
              <div className="flex-1">
                <p className="text-sm font-medium text-gray-900">{file.fileName}</p>
                <p className="text-xs text-gray-500">{formatSize(file.fileSize)} • {file.status}</p>
              </div>
              <span className="text-xs text-gray-500">{formatDate(file.fileId)}</span>
            </div>
          ))
        )}
      </div>
    </div>
  )
}

