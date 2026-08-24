import { render, screen } from '@testing-library/react'

import App from '../src/app/App'

describe('Admin App', () => {
  it('renders the scaffold dashboard', async () => {
    render(<App />)
    expect(await screen.findByText('管理台工程已就绪')).toBeInTheDocument()
  })
})
