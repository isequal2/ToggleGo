import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { mappingService } from '../../services/mappingService'
import MappingTable from '../../components/mappings/MappingTable'
import MappingVersionHistory from '../../components/mappings/MappingVersionHistory'
import MappingViewEditModal from '../../components/mappings/MappingViewEditModal'
import Pagination from '../../components/common/Pagination'
import Modal from '../../components/common/Modal'

export default function MappingsList() {
  const queryClient = useQueryClient()
  const [page, setPage] = useState(0)
  const [size] = useState(20)
  const [bankIdFilter, setBankIdFilter] = useState<string>('')
  const [isActiveFilter, setIsActiveFilter] = useState<boolean | null>(null)
  const [selectedBankId, setSelectedBankId] = useState<string | null>(null)
  const [isCreateModalOpen, setIsCreateModalOpen] = useState(false)
  const [createBankId, setCreateBankId] = useState('')
  const [createMappingDef, setCreateMappingDef] = useState('{}')
  const [viewEditModal, setViewEditModal] = useState<{
    isOpen: boolean
    bankId: string | null
    version: number | null
    mode: 'view' | 'edit'
  }>({
    isOpen: false,
    bankId: null,
    version: null,
    mode: 'view'
  })

  const { data, isLoading } = useQuery({
    queryKey: ['mappings', page, size, bankIdFilter, isActiveFilter],
    queryFn: () => mappingService.listMappings(page, size, bankIdFilter || undefined, isActiveFilter !== null ? isActiveFilter : undefined)
  })

  const activateMutation = useMutation({
    mutationFn: ({ bankId, version }: { bankId: string; version: number }) =>
      mappingService.activateMapping(bankId, version),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['mappings'] })
    }
  })

  const deactivateMutation = useMutation({
    mutationFn: ({ bankId, version }: { bankId: string; version: number }) =>
      mappingService.deactivateMapping(bankId, version),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['mappings'] })
    }
  })

  const deleteMutation = useMutation({
    mutationFn: ({ bankId, version }: { bankId: string; version: number }) =>
      mappingService.deleteMapping(bankId, version),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['mappings'] })
    }
  })

  const { data: existingMappings } = useQuery({
    queryKey: ['mappings', createBankId],
    queryFn: () => mappingService.getMappings(createBankId),
    enabled: !!createBankId && isCreateModalOpen
  })

  const createMutation = useMutation({
    mutationFn: (data: { bankId: string; mappingDefinition: string }) =>
      mappingService.createMapping(data.bankId, data.mappingDefinition),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['mappings'] })
      setIsCreateModalOpen(false)
      setCreateBankId('')
      setCreateMappingDef('{}')
    }
  })

  const handleCreateSubmit = (e: React.FormEvent) => {
    e.preventDefault()
    if (!createBankId || !createMappingDef) {
      alert('Please fill in all fields')
      return
    }
    createMutation.mutate({ bankId: createBankId, mappingDefinition: createMappingDef })
  }

  return (
    <div className="px-4 py-6 sm:px-0">
      <div className="flex justify-between items-center mb-6">
        <h2 className="text-2xl font-bold">Bank Mappings</h2>
        <button
          onClick={() => setIsCreateModalOpen(true)}
          className="bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700"
        >
          Create Mapping
        </button>
      </div>

      <div className="bg-white p-4 rounded-lg shadow mb-6">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Bank ID
            </label>
            <input
              type="text"
              value={bankIdFilter}
              onChange={(e) => {
                setBankIdFilter(e.target.value)
                setPage(0)
              }}
              placeholder="Filter by bank ID..."
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Status
            </label>
            <select
              value={isActiveFilter === null ? '' : isActiveFilter.toString()}
              onChange={(e) => {
                const value = e.target.value
                setIsActiveFilter(value === '' ? null : value === 'true')
                setPage(0)
              }}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
            >
              <option value="">All</option>
              <option value="true">Active</option>
              <option value="false">Inactive</option>
            </select>
          </div>
          <div className="flex items-end">
            <button
              onClick={() => {
                setBankIdFilter('')
                setIsActiveFilter(null)
                setPage(0)
              }}
              className="w-full px-4 py-2 bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200"
            >
              Reset Filters
            </button>
          </div>
        </div>
      </div>

      {isLoading && (
        <div className="text-center py-12">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
        </div>
      )}

      {data && (
        <>
          <MappingTable
            mappings={data.content}
            onViewVersions={(bankId) => setSelectedBankId(bankId)}
            onView={(bankId, version) => setViewEditModal({ isOpen: true, bankId, version, mode: 'view' })}
            onEdit={(bankId, version) => setViewEditModal({ isOpen: true, bankId, version, mode: 'edit' })}
            onActivate={(bankId, version) => activateMutation.mutate({ bankId, version })}
            onDeactivate={(bankId, version) => deactivateMutation.mutate({ bankId, version })}
            onDelete={(bankId, version) => deleteMutation.mutate({ bankId, version })}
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

      {selectedBankId && (
        <MappingVersionHistory
          bankId={selectedBankId}
          onClose={() => setSelectedBankId(null)}
          onView={(bankId, version) => setViewEditModal({ isOpen: true, bankId, version, mode: 'view' })}
        />
      )}

      {/* Create Mapping Modal */}
      <Modal
        isOpen={isCreateModalOpen}
        onClose={() => {
          setIsCreateModalOpen(false)
          setCreateBankId('')
          setCreateMappingDef('{}')
        }}
        title="Create New Bank Mapping"
        size="lg"
      >
        <form onSubmit={handleCreateSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Bank ID
            </label>
            <input
              type="text"
              value={createBankId}
              onChange={(e) => setCreateBankId(e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
              placeholder="e.g., bank-a"
              required
            />
          </div>
          
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Mapping Definition (JSON)
            </label>
            <textarea
              value={createMappingDef}
              onChange={(e) => setCreateMappingDef(e.target.value)}
              rows={12}
              className="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 font-mono text-sm"
              placeholder='{"fieldMappings": [...]}'
              required
            />
            <p className="mt-1 text-xs text-gray-500">
              Enter the mapping definition as a JSON object
            </p>
          </div>

          {existingMappings && existingMappings.length > 0 && (
            <div className="bg-blue-50 border border-blue-200 rounded-md p-4">
              <h4 className="text-sm font-medium text-blue-900 mb-2">Existing Mappings for this Bank</h4>
              <div className="space-y-2">
                {existingMappings.map((m: any) => (
                  <div key={m.id} className="flex justify-between items-center text-sm">
                    <span className="text-blue-700">Version {m.version}</span>
                    <span className={`px-2 py-1 rounded text-xs ${
                      m.isActive ? 'bg-green-100 text-green-800' : 'bg-gray-200 text-gray-600'
                    }`}>
                      {m.isActive ? 'Active' : 'Inactive'}
                    </span>
                  </div>
                ))}
              </div>
            </div>
          )}

          <div className="flex justify-end space-x-3 pt-4 border-t border-gray-200">
            <button
              type="button"
              onClick={() => {
                setIsCreateModalOpen(false)
                setCreateBankId('')
                setCreateMappingDef('{}')
              }}
              className="px-4 py-2 text-gray-700 bg-gray-100 rounded-md hover:bg-gray-200"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={createMutation.isPending}
              className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50"
            >
              {createMutation.isPending ? 'Creating...' : 'Create Mapping'}
            </button>
          </div>
        </form>
      </Modal>

      {/* View/Edit Mapping Modal */}
      {viewEditModal.bankId && viewEditModal.version && (
        <MappingViewEditModal
          isOpen={viewEditModal.isOpen}
          onClose={() => setViewEditModal({ isOpen: false, bankId: null, version: null, mode: 'view' })}
          bankId={viewEditModal.bankId}
          version={viewEditModal.version}
          mode={viewEditModal.mode}
        />
      )}
    </div>
  )
}

