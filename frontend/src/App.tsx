import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import AdminLayout from './components/layouts/AdminLayout'
import OperatorLayout from './components/layouts/OperatorLayout'
import MappingEditor from './pages/admin/MappingEditor'
import SimulationViewer from './pages/admin/SimulationViewer'
import FileUpload from './pages/admin/FileUpload'
import Dashboard from './pages/admin/Dashboard'
import PaymentBatches from './pages/operator/PaymentBatches'
import BatchDetail from './pages/operator/BatchDetail'

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/admin" element={<AdminLayout />}>
          <Route index element={<Navigate to="dashboard" replace />} />
          <Route path="dashboard" element={<Dashboard />} />
          <Route path="mappings" element={<MappingEditor />} />
          <Route path="simulation" element={<SimulationViewer />} />
          <Route path="upload" element={<FileUpload />} />
        </Route>
        <Route path="/operator" element={<OperatorLayout />}>
          <Route index element={<Navigate to="batches" replace />} />
          <Route path="batches" element={<PaymentBatches />} />
          <Route path="batches/:batchId" element={<BatchDetail />} />
        </Route>
        <Route path="/" element={<Navigate to="/admin/dashboard" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App

