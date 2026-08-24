import type { PropsWithChildren } from 'react'
import { render, screen } from '@testing-library/react'
import { vi } from 'vitest'

import HomePage from '../src/pages/home'

vi.mock('@tarojs/components', () => ({
  View: ({ children }: PropsWithChildren) => <div>{children}</div>,
  Text: ({ children }: PropsWithChildren) => <span>{children}</span>,
}))

describe('HomePage', () => {
  it('renders the scaffold status', () => {
    render(<HomePage />)
    expect(screen.getByText('小程序工程已就绪')).toBeTruthy()
  })
})
