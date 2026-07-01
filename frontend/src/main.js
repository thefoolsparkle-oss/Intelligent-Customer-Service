import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'
import piniaPluginPersist from 'pinia-plugin-persist'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/display.css'
import locale from 'element-plus/dist/locale/zh-cn.mjs'
import Vant from 'vant'
import 'vant/lib/index.css'
import './style.css'

const app = createApp(App)

const pinia = createPinia()
pinia.use(piniaPluginPersist)

app.use(pinia)
app.use(router)
app.use(ElementPlus, { locale })
app.use(Vant)

app.mount('#app')
