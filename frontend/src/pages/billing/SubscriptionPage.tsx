import { useQuery } from '@tanstack/react-query'
import { authService } from '../../services/authService'

export default function SubscriptionPage() {
  const { data: tenant, isLoading } = useQuery({
    queryKey: ['currentTenant'],
    queryFn: () => authService.getCurrentTenant()
  })

  const plans = [
    {
      name: 'FREE',
      monthlyFee: 0,
      pricePerFile: 0,
      includedFiles: 10,
      features: ['Up to 10 files/month', 'Basic support']
    },
    {
      name: 'BASIC',
      monthlyFee: 99,
      pricePerFile: 0.5,
      includedFiles: 100,
      features: ['Up to 100 files/month', 'Priority support', 'Custom mappings']
    },
    {
      name: 'PROFESSIONAL',
      monthlyFee: 499,
      pricePerFile: 0.25,
      includedFiles: 1000,
      features: ['Up to 1,000 files/month', '24/7 support', 'API access', 'Advanced features']
    },
    {
      name: 'ENTERPRISE',
      monthlyFee: 999,
      pricePerFile: 0.1,
      includedFiles: 10000,
      features: ['Unlimited files', 'Dedicated support', 'SLA guarantee', 'On-premise option']
    }
  ]

  if (isLoading) {
    return (
      <div className="px-4 py-6 sm:px-0">
        <div className="text-center py-12">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
        </div>
      </div>
    )
  }

  const currentPlan = tenant?.subscriptionPlan || 'FREE'

  return (
    <div className="px-4 py-6 sm:px-0">
      <h2 className="text-2xl font-bold mb-6">Subscription & Billing</h2>

      <div className="bg-white p-6 rounded-lg shadow mb-6">
        <h3 className="text-lg font-semibold mb-4">Current Plan</h3>
        <div className="flex items-center justify-between">
          <div>
            <p className="text-2xl font-bold">{currentPlan}</p>
            <p className="text-gray-600 mt-1">Active subscription</p>
          </div>
          <button className="bg-blue-600 text-white px-6 py-2 rounded-md hover:bg-blue-700">
            Upgrade Plan
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {plans.map((plan) => (
          <div
            key={plan.name}
            className={`bg-white rounded-lg border-2 p-6 ${
              plan.name === currentPlan
                ? 'border-blue-600 shadow-lg'
                : 'border-gray-200'
            }`}
          >
            <div className="text-center mb-4">
              <h3 className="text-xl font-bold text-gray-900 mb-2">{plan.name}</h3>
              <div className="mb-2">
                <span className="text-3xl font-bold">${plan.monthlyFee}</span>
                <span className="text-gray-600">/month</span>
              </div>
              <p className="text-sm text-gray-600">
                ${plan.pricePerFile.toFixed(4)} per file after {plan.includedFiles} included
              </p>
            </div>
            <ul className="space-y-2 mb-6">
              {plan.features.map((feature, index) => (
                <li key={index} className="flex items-start text-sm text-gray-600">
                  <svg className="h-5 w-5 text-green-500 mr-2 flex-shrink-0" fill="currentColor" viewBox="0 0 20 20">
                    <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clipRule="evenodd" />
                  </svg>
                  {feature}
                </li>
              ))}
            </ul>
            {plan.name === currentPlan ? (
              <button className="w-full bg-gray-200 text-gray-700 py-2 rounded-md cursor-not-allowed" disabled>
                Current Plan
              </button>
            ) : (
              <button className="w-full bg-blue-600 text-white py-2 rounded-md hover:bg-blue-700">
                {plan.name === 'ENTERPRISE' ? 'Contact Sales' : 'Upgrade'}
              </button>
            )}
          </div>
        ))}
      </div>
    </div>
  )
}

