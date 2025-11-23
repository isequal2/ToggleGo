import { createContext, useContext, useState, useCallback, ReactNode } from 'react'
import ConfirmDialog from '../components/common/ConfirmDialog'

type ConfirmVariant = 'default' | 'danger' | 'warning' | 'success'

interface ConfirmOptions {
  title?: string
  message: string
  confirmLabel?: string
  cancelLabel?: string
  variant?: ConfirmVariant
}

type ConfirmFunction = (options: ConfirmOptions) => Promise<boolean>

interface ConfirmDialogState extends ConfirmOptions {
  resolve: (value: boolean) => void
}

const ConfirmDialogContext = createContext<ConfirmFunction | undefined>(undefined)

export function ConfirmDialogProvider({ children }: { children: ReactNode }) {
  const [dialogState, setDialogState] = useState<ConfirmDialogState | null>(null)

  const confirm = useCallback((options: ConfirmOptions) => {
    return new Promise<boolean>((resolve) => {
      setDialogState({
        title: options.title || 'Confirm Action',
        message: options.message,
        confirmLabel: options.confirmLabel || 'Confirm',
        cancelLabel: options.cancelLabel || 'Cancel',
        variant: options.variant || 'default',
        resolve
      })
    })
  }, [])

  const handleClose = useCallback((result: boolean) => {
    if (dialogState) {
      dialogState.resolve(result)
      setDialogState(null)
    }
  }, [dialogState])

  return (
    <ConfirmDialogContext.Provider value={confirm}>
      {children}
      {dialogState && (
        <ConfirmDialog
          isOpen={true}
          title={dialogState.title}
          message={dialogState.message}
          confirmLabel={dialogState.confirmLabel}
          cancelLabel={dialogState.cancelLabel}
          variant={dialogState.variant}
          onConfirm={() => handleClose(true)}
          onCancel={() => handleClose(false)}
        />
      )}
    </ConfirmDialogContext.Provider>
  )
}

export function useConfirmDialog() {
  const context = useContext(ConfirmDialogContext)
  if (!context) {
    throw new Error('useConfirmDialog must be used within a ConfirmDialogProvider')
  }
  return context
}

