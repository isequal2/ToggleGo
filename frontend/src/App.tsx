import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './contexts/AuthContext'
import { ConfirmDialogProvider } from './contexts/ConfirmDialogContext'
import PublicLayout from './components/public/PublicLayout'
import AdminLayout from './components/layouts/AdminLayout'
import OperatorLayout from './components/layouts/OperatorLayout'
import ProtectedRoute from './components/common/ProtectedRoute'
import LandingPage from './pages/public/LandingPage'
import AboutPage from './pages/public/AboutPage'
import PricingPage from './pages/public/PricingPage'
import ContactPage from './pages/public/ContactPage'
import LoginPage from './pages/auth/LoginPage'
import { SignupPage } from './pages/auth/SignupPage'
import UserSignupPage from './pages/auth/UserSignupPage'
import { PendingApprovalPage } from './pages/auth/PendingApprovalPage'
import MappingsList from './pages/admin/MappingsList'
import FilesList from './pages/admin/FilesList'
import ViewTransformedFile from './pages/admin/ViewTransformedFile'
import UserManagement from './pages/admin/UserManagement'

import TenantManagement from './pages/admin/TenantManagement'
import TenantApproval from './pages/admin/TenantApproval'
import UsagePage from './pages/billing/UsagePage'
import SubscriptionPage from './pages/billing/SubscriptionPage'
import ConversionsList from './pages/admin/ConversionsList'
import SettingsPage from './pages/admin/SettingsPage'
import Dashboard from './pages/admin/Dashboard'
import PaymentBatches from './pages/operator/PaymentBatches'
import BatchDetail from './pages/operator/BatchDetail'

function App() {
  return (
    <AuthProvider>
      <ConfirmDialogProvider>
        <BrowserRouter>
          <Routes>
            {/* Public routes */}
            <Route path="/" element={<PublicLayout />}>
              <Route index element={<LandingPage />} />
              <Route path="about" element={<AboutPage />} />
              <Route path="pricing" element={<PricingPage />} />
              <Route path="contact" element={<ContactPage />} />
            </Route>

            {/* Auth routes */}
            <Route path="/auth/login" element={<LoginPage />} />
            <Route path="/auth/signup" element={<SignupPage />} />
            <Route path="/auth/signup-user" element={<UserSignupPage />} />
            <Route path="/auth/pending-approval" element={<PendingApprovalPage />} />

            {/* Protected admin routes */}
            <Route
              path="/admin"
              element={
                <ProtectedRoute>
                  <AdminLayout />
                </ProtectedRoute>
              }
            >
              <Route index element={<Navigate to="dashboard" replace />} />
              <Route path="dashboard" element={<Dashboard />} />
              <Route path="files" element={<FilesList />} />
              <Route path="files/:fileId/transformed" element={<ViewTransformedFile />} />
              <Route path="mappings" element={<MappingsList />} />
              <Route path="users" element={<UserManagement />} />

              <Route path="tenants" element={<TenantManagement />} />
              <Route path="tenants/approval" element={<TenantApproval />} />
              <Route path="billing/usage" element={<UsagePage />} />
              <Route path="billing/subscription" element={<SubscriptionPage />} />
              <Route path="conversions" element={<ConversionsList />} />
              <Route path="settings" element={<SettingsPage />} />
            </Route>

            {/* Protected operator routes */}
            <Route
              path="/operator"
              element={
                <ProtectedRoute>
                  <OperatorLayout />
                </ProtectedRoute>
              }
            >
              <Route index element={<Navigate to="batches" replace />} />
              <Route path="batches" element={<PaymentBatches />} />
              <Route path="batches/:batchId" element={<BatchDetail />} />
            </Route>
          </Routes>
        </BrowserRouter>
      </ConfirmDialogProvider>
    </AuthProvider>
  )
}

export default App

