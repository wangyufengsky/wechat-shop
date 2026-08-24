import { ShopOutlined } from '@ant-design/icons'
import { Layout, Space, Tag, Typography } from 'antd'
import { Outlet } from 'react-router-dom'

import styles from './AdminLayout.module.css'

const { Header, Content } = Layout

export function AdminLayout() {
  return (
    <Layout className={styles.shell}>
      <Header className={styles.header}>
        <Space size={12}>
          <span className={styles.brandIcon} aria-hidden="true">
            <ShopOutlined />
          </span>
          <Typography.Text className={styles.brand}>微信商城管理台</Typography.Text>
          <Tag color="green">工程骨架</Tag>
        </Space>
      </Header>
      <Content className={styles.content}>
        <Outlet />
      </Content>
    </Layout>
  )
}
