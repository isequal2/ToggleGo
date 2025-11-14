import { useParams } from 'react-router-dom'

export default function BatchDetail() {
  const { batchId } = useParams()
  
  return (
    <div className="px-4 py-6 sm:px-0">
      <h2 className="text-2xl font-bold mb-6">Batch Details: {batchId}</h2>
      <div className="bg-white shadow rounded-lg p-6">
        <p className="text-gray-600">Reconciliation details and line-level results will be displayed here.</p>
      </div>
    </div>
  )
}

