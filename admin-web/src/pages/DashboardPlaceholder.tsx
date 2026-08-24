import { CheckCircleOutlined } from '@ant-design/icons'
import { Card, Space, Typography } from 'antd'

import styles from './DashboardPlaceholder.module.css'

export function DashboardPlaceholder() {
  return (
    <Card className={styles.card} bordered={false}>
      <Space direction="vertical" size={12}>
        <CheckCircleOutlined className={styles.icon} />
        <Typography.Title level={2} className={styles.title}>
          管理台工程已就绪
        </Typography.Title>
        <Typography.Text type="secondary">
          业务菜单和页面将在对应模块实施时逐步加入。
        </Typography.Text>
      </Space>
    </Card>
  )
}
