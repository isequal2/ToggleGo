import { Link } from 'react-router-dom'

export default function PricingPage() {
  const plans = [
    {
      name: 'Free',
      price: '$0',
      description: 'Perfect for getting started',
      features: [
        'Up to 10 files per month',
        'Basic transformation',
        'Email support',
        'Standard processing speed'
      ],
      cta: 'Get started',
      popular: false
    },
    {
      name: 'Basic',
      price: '$99',
      description: 'For small businesses',
      features: [
        'Up to 100 files per month',
        'Advanced transformation',
        'Priority support',
        'Faster processing',
        'Custom mappings'
      ],
      cta: 'Start free trial',
      popular: true
    },
    {
      name: 'Professional',
      price: '$499',
      description: 'For growing companies',
      features: [
        'Up to 1,000 files per month',
        'All transformation features',
        '24/7 support',
        'Fastest processing',
        'Unlimited mappings',
        'API access'
      ],
      cta: 'Start free trial',
      popular: false
    },
    {
      name: 'Enterprise',
      price: 'Custom',
      description: 'For large organizations',
      features: [
        'Unlimited files',
        'All features',
        'Dedicated support',
        'Custom SLA',
        'On-premise option',
        'SLA guarantee'
      ],
      cta: 'Contact sales',
      popular: false
    }
  ]

  return (
    <div className="bg-white">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <div className="text-center">
          <h1 className="text-4xl font-bold text-gray-900 mb-4">Pricing</h1>
          <p className="text-xl text-gray-600 mb-12">
            Choose the plan that's right for you. All plans include per-file processing charges.
          </p>
        </div>

        <div className="grid grid-cols-1 gap-8 md:grid-cols-2 lg:grid-cols-4">
          {plans.map((plan) => (
            <div
              key={plan.name}
              className={`relative rounded-lg border-2 p-8 ${
                plan.popular
                  ? 'border-blue-600 shadow-lg scale-105'
                  : 'border-gray-200'
              }`}
            >
              {plan.popular && (
                <div className="absolute top-0 left-1/2 transform -translate-x-1/2 -translate-y-1/2">
                  <span className="bg-blue-600 text-white px-3 py-1 rounded-full text-sm font-medium">
                    Most Popular
                  </span>
                </div>
              )}
              
              <div className="text-center">
                <h3 className="text-2xl font-bold text-gray-900 mb-2">{plan.name}</h3>
                <div className="mb-4">
                  <span className="text-4xl font-bold text-gray-900">{plan.price}</span>
                  {plan.price !== 'Custom' && <span className="text-gray-600">/month</span>}
                </div>
                <p className="text-gray-600 mb-6">{plan.description}</p>
              </div>

              <ul className="space-y-4 mb-8">
                {plan.features.map((feature, index) => (
                  <li key={index} className="flex items-start">
                    <svg
                      className="flex-shrink-0 h-5 w-5 text-green-500 mr-2"
                      fill="currentColor"
                      viewBox="0 0 20 20"
                    >
                      <path
                        fillRule="evenodd"
                        d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z"
                        clipRule="evenodd"
                      />
                    </svg>
                    <span className="text-gray-600">{feature}</span>
                  </li>
                ))}
              </ul>

              <Link
                to={plan.name === 'Enterprise' ? '/contact' : '/auth/signup'}
                className={`block w-full text-center py-3 px-4 rounded-md font-medium ${
                  plan.popular
                    ? 'bg-blue-600 text-white hover:bg-blue-700'
                    : 'bg-gray-100 text-gray-900 hover:bg-gray-200'
                }`}
              >
                {plan.cta}
              </Link>
            </div>
          ))}
        </div>

        <div className="mt-12 text-center">
          <p className="text-gray-600">
            All plans include per-file processing charges. Contact us for detailed pricing information.
          </p>
        </div>
      </div>
    </div>
  )
}

