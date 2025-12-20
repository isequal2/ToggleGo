import { useState, useRef, useEffect } from 'react'
import { useAuth } from '../../contexts/AuthContext'
import { userService } from '../../services/userService'
import { useQuery } from '@tanstack/react-query'

export default function ImpersonationDropdown() {
  const { user, impersonatingUser, originalUser, startImpersonation, stopImpersonation } = useAuth()
  const [isOpen, setIsOpen] = useState(false)
  const [searchQuery, setSearchQuery] = useState('')
  const [selectedUserId, setSelectedUserId] = useState('')
  const dropdownRef = useRef<HTMLDivElement>(null)

  const isSuperAdmin = user?.roles?.includes('SUPER_ADMIN') || originalUser?.roles?.includes('SUPER_ADMIN')

  // Fetch users for impersonation (only if superadmin)
  const { data: usersData } = useQuery({
    queryKey: ['users', 0, 100, searchQuery],
    queryFn: () => userService.listUsers(0, 100, searchQuery || undefined),
    enabled: isSuperAdmin && isOpen && !impersonatingUser
  })

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target as Node)) {
        setIsOpen(false)
      }
    }

    if (isOpen) {
      document.addEventListener('mousedown', handleClickOutside)
    }

    return () => {
      document.removeEventListener('mousedown', handleClickOutside)
    }
  }, [isOpen])

  const handleImpersonate = async () => {
    if (!selectedUserId) return
    try {
      await startImpersonation(selectedUserId)
      setIsOpen(false)
      setSelectedUserId('')
      setSearchQuery('')
    } catch (error) {
      console.error('Failed to impersonate user:', error)
      alert('Failed to impersonate user. Please try again.')
    }
  }

  if (!isSuperAdmin) {
    return null
  }

  if (impersonatingUser) {
    return (
      <div className="relative" ref={dropdownRef}>
        <div className="bg-yellow-50 border border-yellow-200 rounded-md px-4 py-2 flex items-center space-x-3">
          <span className="text-sm text-yellow-800">
            Impersonating: <strong>{impersonatingUser.firstName} {impersonatingUser.lastName}</strong> ({impersonatingUser.email})
          </span>
          <button
            onClick={stopImpersonation}
            className="text-sm bg-yellow-600 text-white px-3 py-1 rounded hover:bg-yellow-700"
          >
            Exit Impersonation
          </button>
        </div>
      </div>
    )
  }

  return (
    <div className="relative" ref={dropdownRef}>
      <button
        onClick={() => setIsOpen(!isOpen)}
        className="flex items-center space-x-2 text-sm text-gray-600 hover:text-gray-900 focus:outline-none bg-gray-100 px-3 py-2 rounded-md"
      >
        <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
        </svg>
        <span>Impersonate User</span>
      </button>

      {isOpen && (
        <div className="absolute right-0 mt-2 w-96 bg-white rounded-md shadow-lg z-50 border border-gray-200">
          <div className="p-4">
            <h3 className="text-sm font-semibold text-gray-900 mb-3">Impersonate User</h3>

            <div className="mb-3">
              <input
                type="text"
                placeholder="Search by email..."
                value={searchQuery}
                onChange={(e) => {
                  setSearchQuery(e.target.value)
                  setSelectedUserId('')
                }}
                className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:ring-blue-500 focus:border-blue-500"
              />
            </div>

            <div className="max-h-60 overflow-y-auto mb-3">
              {usersData?.content && usersData.content.length > 0 ? (
                <div className="space-y-1">
                  {usersData.content.map((u) => (
                    <label
                      key={u.id}
                      className={`flex items-center p-2 rounded cursor-pointer hover:bg-gray-50 ${selectedUserId === u.id ? 'bg-blue-50' : ''
                        }`}
                    >
                      <input
                        type="radio"
                        name="user"
                        value={u.id}
                        checked={selectedUserId === u.id}
                        onChange={(e) => setSelectedUserId(e.target.value)}
                        className="mr-2"
                      />
                      <div className="flex-1">
                        <div className="text-sm font-medium text-gray-900">
                          {u.firstName} {u.lastName}
                        </div>
                        <div className="text-xs text-gray-500">{u.email}</div>
                      </div>
                    </label>
                  ))}
                </div>
              ) : (
                <p className="text-sm text-gray-500 text-center py-4">No users found</p>
              )}
            </div>

            <div className="flex space-x-2">
              <button
                onClick={() => {
                  setIsOpen(false)
                  setSelectedUserId('')
                  setSearchQuery('')
                }}
                className="flex-1 px-3 py-2 text-sm bg-gray-100 text-gray-700 rounded-md hover:bg-gray-200"
              >
                Cancel
              </button>
              <button
                onClick={handleImpersonate}
                disabled={!selectedUserId}
                className="flex-1 px-3 py-2 text-sm bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
              >
                Impersonate
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

