import { create } from 'zustand'

type AppShellState = {
  skuPanelOpen: boolean
  setSkuPanelOpen: (open: boolean) => void
}

export const useAppShellStore = create<AppShellState>((set) => ({
  skuPanelOpen: false,
  setSkuPanelOpen: (skuPanelOpen) => set({ skuPanelOpen }),
}))
