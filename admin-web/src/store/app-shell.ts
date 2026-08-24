import { create } from 'zustand'

type AppShellState = {
  menuCollapsed: boolean
  setMenuCollapsed: (collapsed: boolean) => void
}

export const useAppShellStore = create<AppShellState>((set) => ({
  menuCollapsed: false,
  setMenuCollapsed: (menuCollapsed) => set({ menuCollapsed }),
}))
