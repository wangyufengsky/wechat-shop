import { createBrowserRouter } from 'react-router-dom'

import { AdminLayout } from '../layouts/AdminLayout'
import { DashboardPlaceholder } from '../pages/DashboardPlaceholder'

export const router = createBrowserRouter([
  {
    path: '/',
    element: <AdminLayout />,
    children: [{ index: true, element: <DashboardPlaceholder /> }],
  },
])
