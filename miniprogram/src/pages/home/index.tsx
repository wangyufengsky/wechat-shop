import { Text, View } from '@tarojs/components'

import styles from './index.module.scss'

export default function HomePage() {
  return (
    <View className={styles.page}>
      <View className={styles.card}>
        <Text className={styles.eyebrow}>WECHAT SHOP</Text>
        <Text className={styles.title}>小程序工程已就绪</Text>
        <Text className={styles.description}>业务页面将在对应模块实施时逐步加入。</Text>
      </View>
    </View>
  )
}
