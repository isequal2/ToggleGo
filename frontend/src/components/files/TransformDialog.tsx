import { useState, useEffect } from 'react'
import { useMutation, useQuery } from '@tanstack/react-query'
import { transformService, BankMapping } from '../../services/transformService'
import Modal from '../common/Modal'

interface TransformDialogProps {
  isOpen: boolean
  onClose: () => void
  fileId: string
  fileName: string
  onSuccess?: () => void
}

export default function TransformDialog({ isOpen, onClose, fileId, fileName, onSuccess }: TransformDialogProps) {
  const [selectedBankId, setSelectedBankId] = useState<string>('')
  const [selectedVersion, setSelectedVersion] = useState<number | undefined>(undefined)
  const [transformStatus, setTransformStatus] = useState<string>('')

  const { data: bankMappings, isLoading: isLoadingMappings } = useQuery({
    queryKey: ['bankMappings'],
    queryFn: () => transformService.getBankMappings(),
    enabled: isOpen
  })

  const transformMutation = useMutation({
    mutationFn: ({ fileId, bankId, mappingVersion }: { fileId: string; bankId: string; mappingVersion?: number }) =>
      transformService.transformFile(fileId, bankId, mappingVersion),
    onSuccess: () => {
      setTransformStatus('✅ Transformation started successfully! The file status will update automatically.')
      setTimeout(() => {
        setSelectedBankId('')
        setSelectedVersion(undefined)
        setTransformStatus('')
        onSuccess?.()
        onClose()
      }, 2000)
    },
    onError: (error: any) => {
      let errorMessage = 'Transformation failed'
      if (error.response?.status === 404) {
        errorMessage = '❌ File not found'
      } else if (error.response?.status === 400) {
        errorMessage = `❌ ${error.response?.data?.error || 'Invalid request'}`
      } else {
        errorMessage = `❌ Transformation failed: ${error.message || 'Unknown error'}`
      }
      setTransformStatus(errorMessage)
    }
  })

  // Group mappings by bankId
  const groupedMappings = bankMappings?.reduce((acc, mapping) => {
    if (!acc[mapping.bankId]) {
      acc[mapping.bankId] = []
    }
    acc[mapping.bankId].push(mapping)
    return acc
  }, {} as Record<string, BankMapping[]>)

  const selectedBankMappings = selectedBankId ? groupedMappings?.[selectedBankId] || [] : []
  const latestVersion = selectedBankMappings.length > 0 
    ? Math.max(...selectedBankMappings.map(m => m.version))
    : undefined

  useEffect(() => {
    if (selectedBankId && latestVersion && !selectedVersion) {
      setSelectedVersion(latestVersion)
    }
  }, [selectedBankId, latestVersion])

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault()
    if (!selectedBankId) {
      setTransformStatus('❌ Please select a bank template')
      return
    }
    transformMutation.mutate({ fileId, bankId: selectedBankId, mappingVersion: selectedVersion })
  }

  const handleClose = () => {
    setSelectedBankId('')
    setSelectedVersion(undefined)
    setTransformStatus('')
    onClose()
  }

  return (
    <Modal
      isOpen={isOpen}
      onClose={handleClose}
      title="Transform File"
      size="md"
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        <div>
          <p className="text-sm text-gray-600 mb-4">
            Transform <span className="font-medium">{fileName}</span> using a bank template.
          </p>
        </div>

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">
            Bank Template <span className="text-red-500">*</span>
          </label>
          {isLoadingMappings ? (
            <div className="text-sm text-gray-500">Loading bank templates...</div>
          ) : bankMappings && bankMappings.length > 0 ? (
            <select
              value={selectedBankId}
              onChange={(e) => {
                setSelectedBankId(e.target.value)
                setSelectedVersion(undefined)
              }}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              required
            >
              <option value="">Select a bank template</option>
              {Object.keys(groupedMappings || {}).map((bankId) => (
                <option key={bankId} value={bankId}>
                  {bankId} ({groupedMappings![bankId].length} version{groupedMappings![bankId].length !== 1 ? 's' : ''})
                </option>
              ))}
            </select>
          ) : (
            <div className="text-sm text-gray-500">No bank templates available</div>
          )}
        </div>

        {selectedBankId && selectedBankMappings.length > 1 && (
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Mapping Version (Optional)
            </label>
            <select
              value={selectedVersion || latestVersion || ''}
              onChange={(e) => setSelectedVersion(e.target.value ? parseInt(e.target.value) : undefined)}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="">Latest (v{latestVersion})</option>
              {selectedBankMappings
                .sort((a, b) => b.version - a.version)
                .map((mapping) => (
                  <option key={mapping.id} value={mapping.version}>
                    Version {mapping.version}
                  </option>
                ))}
            </select>
            <p className="mt-1 text-xs text-gray-500">
              If not specified, the latest version will be used
            </p>
          </div>
        )}

        {transformStatus && (
          <div className={`p-4 rounded-md ${
            transformStatus.includes('successfully') || transformStatus.startsWith('✅')
              ? 'bg-green-100 text-green-800' 
              : 'bg-red-100 text-red-800'
          }`}>
            <p className="text-sm">{transformStatus}</p>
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
            disabled={transformMutation.isPending || !selectedBankId || isLoadingMappings}
            className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50"
          >
            {transformMutation.isPending ? 'Starting...' : 'Start Transform'}
          </button>
        </div>
      </form>
    </Modal>
  )
}

