import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

/* 全局样式系统 */
import '@/styles/variables.css'
import '@/styles/reset.css'
import '@/styles/category-themes.css'
import '@/styles/element-overrides.css'
import '@/styles/animations.css'
import App from './App.vue'
import router from './router'

const app = createApp(App)

// 注册所有 Element Plus 图标

// Pinia 持久化插件（将 store 数据存入 localStorage，刷新页面后自动恢复登录态）
const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)

app.use(pinia)
app.use(router)
app.use(ElementPlus, { locale: zhCn })

app.mount('#app')
