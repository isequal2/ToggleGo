interface FileFiltersProps {
  statusFilter: string
  fileNameFilter: string
  onStatusChange: (status: string) => void
  onFileNameChange: (fileName: string) => void
  onReset: () => void
}

export default function FileFilters({
  statusFilter,
  fileNameFilter,
  onStatusChange,
  onFileNameChange,
  onReset
}: FileFiltersProps) {
  return (
    <div className="bg-white p-4 rounded-lg shadow mb-6">
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">
            File Name
          </label>
          <input
            type="text"
            value={fileNameFilter}
            onChange={(e) => onFileNameChange(e.target.value)}
            placeholder="Search by file name..."
            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
          />
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">
            Status
          </label>
          <select
            value={statusFilter}
            onChange={(e) => onStatusChange(e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
          >
            <option value="">All Statuses</option>
            <option value="UPLOADED">Uploaded</option>
            <option value="PROCESSING">Processing</option>
            <option value="TRANSFORMED">Transformed</option>
            <option value="FAILED">Failed</option>
          </select>
        </div>
        <div className="flex items-end">
          <button
            onClick={onReset}
            className="w-full px-4 py-2 bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200"
          >
            Reset Filters
          </button>
        </div>
      </div>
    </div>
  )
}

