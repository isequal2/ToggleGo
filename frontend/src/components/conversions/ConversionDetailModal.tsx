import { useQuery } from '@tanstack/react-query'
import { conversionService } from '../../services/conversionService'

interface ConversionDetailModalProps {
  conversionId: string
  onClose: () => void
}

export default function ConversionDetailModal({ conversionId, onClose }: ConversionDetailModalProps) {
  const { data: conversion, isLoading } = useQuery({
    queryKey: ['conversion', conversionId],
    queryFn: () => conversionService.getConversion(conversionId)
  })

  return (
    <div className="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
      <div className="relative top-20 mx-auto p-5 border w-11/12 md:w-3/4 lg:w-1/2 shadow-lg rounded-md bg-white">
        <div className="flex justify-between items-center mb-4">
          <h3 className="text-lg font-bold text-gray-900">Transformation Details</h3>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600"
          >
            <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        {isLoading && (
          <div className="text-center py-8">
            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto"></div>
          </div>
        )}

        {conversion && (
          <div className="space-y-4">
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700">Transformation ID</label>
                <p className="mt-1 text-sm text-gray-900 font-mono">{conversion.id}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">Status</label>
                <p className="mt-1 text-sm text-gray-900">{conversion.status}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">Source File ID</label>
                <p className="mt-1 text-sm text-gray-900 font-mono">{conversion.sourceFileId}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">Bank ID</label>
                <p className="mt-1 text-sm text-gray-900">{conversion.bankId}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">Mapping Version</label>
                <p className="mt-1 text-sm text-gray-900">{conversion.mappingVersion || 'N/A'}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">Created At</label>
                <p className="mt-1 text-sm text-gray-900">
                  {new Date(conversion.createdAt).toLocaleString()}
                </p>
              </div>
              <div className="col-span-2">
                <label className="block text-sm font-medium text-gray-700">Source Storage Path</label>
                <p className="mt-1 text-sm text-gray-900 font-mono text-xs break-all">{conversion.sourceStoragePath}</p>
              </div>
              {conversion.transformedStoragePath && (
                <div className="col-span-2">
                  <label className="block text-sm font-medium text-gray-700">Transformed Storage Path</label>
                  <p className="mt-1 text-sm text-gray-900 font-mono text-xs break-all">{conversion.transformedStoragePath}</p>
                </div>
              )}
              {conversion.errorMessage && (
                <div className="col-span-2">
                  <label className="block text-sm font-medium text-gray-700">Error Message</label>
                  <p className="mt-1 text-sm text-red-600">{conversion.errorMessage}</p>
                </div>
              )}
            </div>
          </div>
        )}

        <div className="mt-6 flex justify-end">
          <button
            onClick={onClose}
            className="px-4 py-2 bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200"
          >
            Close
          </button>
        </div>
      </div>
    </div>
  )
}

