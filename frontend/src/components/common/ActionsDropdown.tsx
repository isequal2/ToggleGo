import { useState, useRef, useEffect } from 'react'

export interface ActionItem {
  label: string
  onClick: () => void
  variant?: 'default' | 'danger' | 'warning' | 'success' | 'info'
  icon?: React.ReactNode
  disabled?: boolean
}

interface ActionsDropdownProps {
  actions: ActionItem[]
  align?: 'left' | 'right'
}

export default function ActionsDropdown({ actions, align = 'right' }: ActionsDropdownProps) {
  const [isOpen, setIsOpen] = useState(false)
  const dropdownRef = useRef<HTMLDivElement>(null)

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

  const getVariantStyles = (variant: ActionItem['variant'] = 'default') => {
    const styles = {
      default: 'text-gray-700 hover:bg-gray-100',
      danger: 'text-red-700 hover:bg-red-50',
      warning: 'text-yellow-700 hover:bg-yellow-50',
      success: 'text-green-700 hover:bg-green-50',
      info: 'text-blue-700 hover:bg-blue-50'
    }
    return styles[variant]
  }

  if (actions.length === 0) {
    return null
  }

  return (
    <div className="relative inline-block text-left" ref={dropdownRef}>
      <button
        type="button"
        onClick={() => setIsOpen(!isOpen)}
        className="inline-flex items-center justify-center w-8 h-8 rounded-full text-gray-400 hover:text-gray-600 hover:bg-gray-100 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2"
        aria-label="Actions"
      >
        <svg className="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
          <path d="M10 6a2 2 0 110-4 2 2 0 010 4zM10 12a2 2 0 110-4 2 2 0 010 4zM10 18a2 2 0 110-4 2 2 0 010 4z" />
        </svg>
      </button>

      {isOpen && (
        <div
          className={`absolute z-50 mt-2 w-48 rounded-md shadow-lg bg-white ring-1 ring-black ring-opacity-5 focus:outline-none ${
            align === 'right' ? 'right-0' : 'left-0'
          }`}
        >
          <div className="py-1" role="menu">
            {actions.map((action, index) => (
              <button
                key={index}
                type="button"
                onClick={() => {
                  if (!action.disabled) {
                    action.onClick()
                    setIsOpen(false)
                  }
                }}
                disabled={action.disabled}
                className={`flex items-center w-full px-4 py-2 text-sm ${getVariantStyles(action.variant)} ${
                  action.disabled ? 'opacity-50 cursor-not-allowed' : ''
                }`}
                role="menuitem"
              >
                {action.icon && <span className="mr-2">{action.icon}</span>}
                {action.label}
              </button>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}

