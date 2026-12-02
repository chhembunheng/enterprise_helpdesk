import { createApp } from 'vue'
import { createVuetify } from 'vuetify'
import {
  VAlert, VApp, VAppBar, VAvatar, VBtn, VCard, VCardActions, VCardText, VChip,
  VCol, VContainer, VDialog, VDivider, VForm, VIcon, VList, VListItem, VMain,
  VNavigationDrawer, VRow, VSelect, VSpacer, VTextField, VTextarea,
} from 'vuetify/components'
import { aliases, mdi } from 'vuetify/iconsets/mdi-svg'
import 'vuetify/styles'
import App from './App.vue'
import './assets/main.css'

const vuetify = createVuetify({
  components: {
    VAlert, VApp, VAppBar, VAvatar, VBtn, VCard, VCardActions, VCardText, VChip,
    VCol, VContainer, VDialog, VDivider, VForm, VIcon, VList, VListItem, VMain,
    VNavigationDrawer, VRow, VSelect, VSpacer, VTextField, VTextarea,
  },
  icons: { defaultSet: 'mdi', aliases, sets: { mdi } },
  defaults: {
    VBtn: { rounded: 'lg', variant: 'text' },
    VCard: { rounded: 'lg', elevation: 0, border: true },
    VTextField: { variant: 'outlined', density: 'comfortable', hideDetails: 'auto' },
    VTextarea: { variant: 'outlined', density: 'comfortable', hideDetails: 'auto' },
    VSelect: { variant: 'outlined', density: 'comfortable', hideDetails: 'auto' },
  },
  theme: {
    defaultTheme: localStorage.getItem('helpdesk_theme') === 'dark' ? 'dark' : 'light',
    themes: {
      light: { dark: false, colors: { primary: '#254fbc', background: '#f5f7fb', surface: '#ffffff' } },
      dark: { dark: true, colors: { primary: '#afc6ff', background: '#111722', surface: '#1c2432' } },
    },
  },
})

createApp(App).use(vuetify).mount('#app')
