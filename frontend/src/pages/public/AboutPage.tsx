export default function AboutPage() {
  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <div className="max-w-3xl mx-auto">
        <h1 className="text-4xl font-bold text-gray-900 mb-8">About ToggleGo Payments</h1>
        
        <div className="prose prose-lg max-w-none">
          <p className="text-gray-600 mb-6">
            ToggleGo Payments is a modern payment processing middleware platform designed to simplify 
            the transformation of payment files from enterprise systems like Workday into bank-specific formats.
          </p>
          
          <h2 className="text-2xl font-semibold text-gray-900 mt-8 mb-4">Our Mission</h2>
          <p className="text-gray-600 mb-6">
            We aim to eliminate the complexity and manual work involved in payment file processing. 
            Our platform automates the entire workflow from file ingestion to bank dispatch, ensuring 
            accuracy, security, and compliance.
          </p>
          
          <h2 className="text-2xl font-semibold text-gray-900 mt-8 mb-4">Key Features</h2>
          <ul className="list-disc list-inside text-gray-600 space-y-2 mb-6">
            <li>Automated file transformation with bank-specific mapping</li>
            <li>Multi-tenant architecture for enterprise security</li>
            <li>Real-time validation and error handling</li>
            <li>Comprehensive audit logging</li>
            <li>RESTful APIs for integration</li>
            <li>Self-service tenant onboarding</li>
          </ul>
          
          <h2 className="text-2xl font-semibold text-gray-900 mt-8 mb-4">Technology</h2>
          <p className="text-gray-600 mb-6">
            Built with modern technologies including Spring Boot, React, PostgreSQL, RabbitMQ, and MinIO. 
            Our architecture is designed for scalability, reliability, and security.
          </p>
        </div>
      </div>
    </div>
  )
}

