import { createApp } from 'vue'
import App from './App.vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import router from './router'   // 注意这里是 './router'（指向 router 文件夹，会自动找 index.js）

const app = createApp(App)
app.use(ElementPlus)
app.use(router)
app.mount('#app')