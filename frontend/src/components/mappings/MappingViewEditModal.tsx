import { useState, useEffect } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { mappingService, MappingDetail } from '../../services/mappingService'
import Modal from '../common/Modal'

interface MappingViewEditModalProps {
  isOpen: boolean
  onClose: () => void
  bankId: string
  version: number
  mode: 'view' | 'edit'
}

export default function MappingViewEditModal({
  isOpen,
  onClose,
  bankId,
  version,
  mode: initialMode
}: MappingViewEditModalProps) {
  const queryClient = useQueryClient()
  const [mode, setMode] = useState<'view' | 'edit'>(initialMode)
  const [mappingDef, setMappingDef] = useState('')
  const [isEditing, setIsEditing] = useState(false)

  const { data: mapping, isLoading } = useQuery({
    queryKey: ['mapping', bankId, version],
    queryFn: () => mappingService.getMappingVersion(bankId, version),
    enabled: isOpen && !!bankId && !!version
  })

  useEffect(() => {
    if (mapping) {
      setMappingDef(mapping.mappingDefinition || '{}')
      setMode(initialMode)
      setIsEditing(initialMode === 'edit')
    }
  }, [mapping, initialMode])

  const updateMutation = useMutation({
    mutationFn: (mappingDefinition: string) =>
      mappingService.updateMapping(bankId, mappingDefinition),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['mappings'] })
      queryClient.invalidateQueries({ queryKey: ['mapping', bankId] })
      onClose()
      setMode('view')
      setIsEditing(false)
    }
  })

  const handleEdit = () => {
    setIsEditing(true)
    setMode('edit')
  }

  const handleCancel = () => {
    if (mapping) {
      setMappingDef(mapping.mappingDefinition || '{}')
    }
    setIsEditing(false)
    setMode('view')
  }

  const handleSave = (e: React.FormEvent) => {
    e.preventDefault()
    if (!mappingDef.trim()) {
      alert('Mapping definition cannot be empty')
      return
    }
    try {
      JSON.parse(mappingDef) // Validate JSON
      updateMutation.mutate(mappingDef)
    } catch (error) {
      alert('Invalid JSON format. Please check your mapping definition.')
    }
  }

  const formatJSON = () => {
    try {
      const parsed = JSON.parse(mappingDef)
      setMappingDef(JSON.stringify(parsed, null, 2))
    } catch (error) {
      alert('Invalid JSON format')
    }
  }

  if (!isOpen) return null

  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title={`${isEditing ? 'Edit' : 'View'} Mapping - ${bankId} v${version}`}
      size="xl"
    >
      {isLoading ? (
        <div className="text-center py-8">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto"></div>
        </div>
      ) : mapping ? (
        <div className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Bank ID</label>
              <p className="text-sm text-gray-900">{mapping.bankId}</p>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Version</label>
              <p className="text-sm text-gray-900">v{mapping.version}</p>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Status</label>
              <span className={`inline-flex px-2 py-1 text-xs font-semibold rounded-full ${
                mapping.isActive 
                  ? 'bg-green-100 text-green-800' 
                  : 'bg-gray-100 text-gray-800'
              }`}>
                {mapping.isActive ? 'Active' : 'Inactive'}
              </span>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Created</label>
              <p className="text-sm text-gray-900">
                {new Date(mapping.createdAt).toLocaleDateString()}
              </p>
            </div>
          </div>

          <div>
            <div className="flex justify-between items-center mb-2">
              <label className="block text-sm font-medium text-gray-700">
                Mapping Definition (JSON)
              </label>
              {!isEditing && (
                <button
                  onClick={handleEdit}
                  className="text-sm text-blue-600 hover:text-blue-700"
                >
                  Edit
                </button>
              )}
              {isEditing && (
                <button
                  onClick={formatJSON}
                  className="text-sm text-gray-600 hover:text-gray-700"
                  type="button"
                >
                  Format JSON
                </button>
              )}
            </div>
            {isEditing ? (
              <textarea
                value={mappingDef}
                onChange={(e) => setMappingDef(e.target.value)}
                rows={20}
                className="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 font-mono text-sm"
                placeholder='{"fieldMappings": [...]}'
              />
            ) : (
              <pre className="w-full px-3 py-2 border border-gray-300 rounded-md bg-gray-50 font-mono text-sm overflow-auto max-h-96">
                {mapping.mappingDefinition ? JSON.stringify(JSON.parse(mapping.mappingDefinition), null, 2) : '{}'}
              </pre>
            )}
            {isEditing && (
              <p className="mt-1 text-xs text-gray-500">
                Note: Editing will create a new version. The current version will be deactivated.
              </p>
            )}
          </div>

          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-200">
            {isEditing ? (
              <>
                <button
                  type="button"
                  onClick={handleCancel}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-md hover:bg-gray-200"
                >
                  Cancel
                </button>
                <button
                  onClick={handleSave}
                  disabled={updateMutation.isPending}
                  className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50"
                >
                  {updateMutation.isPending ? 'Saving...' : 'Save as New Version'}
                </button>
              </>
            ) : (
              <button
                onClick={onClose}
                className="px-4 py-2 bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200"
              >
                Close
              </button>
            )}
          </div>
        </div>
      ) : (
        <div className="text-center py-8 text-gray-500">
          Mapping not found
        </div>
      )}
    </Modal>
  )
}

