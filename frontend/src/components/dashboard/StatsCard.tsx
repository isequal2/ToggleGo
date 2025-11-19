interface StatsCardProps {
  title: string
  value: string | number
  icon?: React.ReactNode
  color?: 'blue' | 'green' | 'purple' | 'yellow'
}

export default function StatsCard({ title, value, icon, color = 'blue' }: StatsCardProps) {
  const colorClasses = {
    blue: 'bg-blue-600',
    green: 'bg-green-600',
    purple: 'bg-purple-600',
    yellow: 'bg-yellow-600'
  }

  return (
    <div className="bg-white p-6 rounded-lg shadow">
      <div className="flex items-center justify-between">
        <div>
          <h3 className="text-lg font-semibold mb-2 text-gray-600">{title}</h3>
          <p className={`text-3xl font-bold ${colorClasses[color].replace('bg-', 'text-')}`}>
            {value}
          </p>
        </div>
        {icon && (
          <div className={`${colorClasses[color]} p-3 rounded-full text-white`}>
            {icon}
          </div>
        )}
      </div>
    </div>
  )
}

