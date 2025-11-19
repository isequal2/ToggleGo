import { useLocation } from 'react-router-dom'

export default function PendingApprovalPage() {
  const location = useLocation()
  const tenantId = location.state?.tenantId

  return (
    <div className="min-h-screen bg-gray-50 flex items-center justify-center py-12 px-4 sm:px-6 lg:px-8">
      <div className="max-w-md w-full bg-white shadow rounded-lg p-8 text-center">
        <div className="mb-6">
          <svg
            className="mx-auto h-12 w-12 text-yellow-500"
            fill="none"
            viewBox="0 0 24 24"
            stroke="currentColor"
          >
            <path
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeWidth={2}
              d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z"
            />
          </svg>
        </div>
        <h2 className="text-2xl font-bold text-gray-900 mb-4">Account Pending Approval</h2>
        <p className="text-gray-600 mb-6">
          Thank you for signing up! Your account has been created and is pending approval from our admin team.
          {tenantId && (
            <span className="block mt-2 text-sm">
              Your tenant ID: <code className="bg-gray-100 px-2 py-1 rounded">{tenantId}</code>
            </span>
          )}
        </p>
        <p className="text-gray-600 mb-6">
          You will receive an email notification once your account has been approved. This usually takes 1-2 business days.
        </p>
        <a
          href="/"
          className="inline-block bg-blue-600 text-white px-6 py-2 rounded-md font-medium hover:bg-blue-700"
        >
          Return to Home
        </a>
      </div>
    </div>
  )
}

