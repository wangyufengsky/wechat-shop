import { Component, type ErrorInfo, type PropsWithChildren } from 'react'
import { Result } from 'antd'

type State = { failed: boolean }

export class AppErrorBoundary extends Component<PropsWithChildren, State> {
  state: State = { failed: false }

  static getDerivedStateFromError(): State {
    return { failed: true }
  }

  componentDidCatch(error: Error, info: ErrorInfo) {
    console.error('Admin shell render failed', error, info.componentStack)
  }

  render() {
    if (this.state.failed) {
      return <Result status="error" title="页面加载失败" subTitle="请刷新页面后重试" />
    }
    return this.props.children
  }
}
