import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import pinia from './store'
import { setupElementPlus } from './plugins/element-plus'
import { setupDirectives } from './directives'
import './assets/styles/index.scss'

const app = createApp(App)

app.use(pinia)
app.use(router)

setupElementPlus(app)
setupDirectives(app)

app.mount('#app')
