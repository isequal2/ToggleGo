import { useState } from 'react'
import { useMutation, useQuery } from '@tanstack/react-query'
import { mappingService } from '../../services/mappingService'

export default function MappingEditor() {
  const [bankId, setBankId] = useState('')
  const [mappingDef, setMappingDef] = useState('{}')
  
  const { data: mappings } = useQuery({
    queryKey: ['mappings', bankId],
    queryFn: () => mappingService.getMappings(bankId),
    enabled: !!bankId
  })
  
  const createMutation = useMutation({
    mutationFn: (data: { bankId: string; mappingDefinition: string }) =>
      mappingService.createMapping(data.bankId, data.mappingDefinition),
    onSuccess: () => {
      alert('Mapping created successfully')
      setMappingDef('{}')
    }
  })
  
  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault()
    if (!bankId || !mappingDef) {
      alert('Please fill in all fields')
      return
    }
    createMutation.mutate({ bankId, mappingDefinition: mappingDef })
  }
  
  return (
    <div className="px-4 py-6 sm:px-0">
      <div className="border-4 border-dashed border-gray-200 rounded-lg p-8">
        <h2 className="text-2xl font-bold mb-6">Bank Mapping Editor</h2>
        
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Bank ID
            </label>
            <input
              type="text"
              value={bankId}
              onChange={(e) => setBankId(e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
              placeholder="e.g., bank-a"
            />
          </div>
          
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Mapping Definition (JSON)
            </label>
            <textarea
              value={mappingDef}
              onChange={(e) => setMappingDef(e.target.value)}
              rows={10}
              className="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 font-mono text-sm"
              placeholder='{"fieldMappings": [...]}'
            />
          </div>
          
          <button
            type="submit"
            disabled={createMutation.isPending}
            className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50"
          >
            {createMutation.isPending ? 'Creating...' : 'Create Mapping'}
          </button>
        </form>
        
        {mappings && mappings.length > 0 && (
          <div className="mt-8">
            <h3 className="text-lg font-semibold mb-4">Existing Mappings</h3>
            <div className="space-y-2">
              {mappings.map((m: any) => (
                <div key={m.id} className="p-4 bg-gray-100 rounded-md">
                  <div className="flex justify-between">
                    <span className="font-medium">Version {m.version}</span>
                    <span className={`px-2 py-1 rounded text-xs ${
                      m.isActive ? 'bg-green-100 text-green-800' : 'bg-gray-200 text-gray-600'
                    }`}>
                      {m.isActive ? 'Active' : 'Inactive'}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  )
}

