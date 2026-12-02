<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useTheme } from 'vuetify'
import {
  mdiAccountOutline, mdiBellOutline, mdiCalendarOutline, mdiCheckCircleOutline,
  mdiCircleOutline, mdiClose, mdiHeadset, mdiLogout, mdiMoonWaningCrescent,
  mdiPlus, mdiProgressClock, mdiRefresh, mdiWeatherSunny, mdiTrayFull,
} from '@mdi/js'
import { authApi } from './services/authApi'
import { ticketApi } from './services/ticketApi'
import { listNotifications } from './services/notificationApi'

const statuses = ['OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED']
const priorities = ['LOW', 'MEDIUM', 'HIGH', 'URGENT']
const blank = () => ({ title: '', description: '', department: '', assignedTo: '', dueDate: '', priority: 'MEDIUM', status: 'OPEN' })
const storedUser = () => JSON.parse(localStorage.getItem('helpdesk_user') || 'null')
const user = ref(storedUser())
const tickets = ref([])
const notifications = ref([])
const error = ref('')
const boardError = ref('')
const feedError = ref('')
const theme = useTheme()
const showFeed = ref(false)
const showEditor = ref(false)
const deleteTarget = ref(null)
const busy = ref(false)
const actionError = ref('')
const statusIcons = { OPEN: mdiCircleOutline, IN_PROGRESS: mdiProgressClock, RESOLVED: mdiCheckCircleOutline, CLOSED: mdiTrayFull }
const statusColors = { OPEN: 'primary', IN_PROGRESS: 'warning', RESOLVED: 'success', CLOSED: 'secondary' }
const priorityColors = { LOW: 'secondary', MEDIUM: 'primary', HIGH: 'warning', URGENT: 'error' }
const required = value => !!value?.trim() || 'This field is required.'
const emailRule = value => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value || '') || 'Enter a valid email address.'
const passwordRule = value => value?.length >= 8 || 'Use at least 8 characters.'
const mode = ref('login')
const auth = ref({ username: '', email: '', password: '' })
const editing = ref(null)
const form = ref(blank())
const columns = computed(() => statuses.map(status => ({ status, tickets: tickets.value.filter(t => t.status === status) })))
const nice = value => value.replace('_', ' ').toLowerCase().replace(/\b\w/g, c => c.toUpperCase())
const priorityOptions = priorities.map(value => ({ title: nice(value), value }))
const statusOptions = statuses.map(value => ({ title: nice(value), value }))
let revision = 0
let loading = false
let timer

async function load() {
  if (!user.value) return
  const current = ++revision
  loading = true
  async function refresh(fetchRows, rows, message) {
    try {
      const result = await fetchRows()
      if (current === revision) {
        rows.value = result
        message.value = ''
      }
    } catch (e) {
      if (current === revision) message.value = e.message
    }
  }
  await Promise.all([
    refresh(ticketApi.list, tickets, boardError),
    refresh(listNotifications, notifications, feedError),
  ])
  if (current === revision) loading = false
}

function sessionChanged() {
  ++revision
  showFeed.value = showEditor.value = false
  deleteTarget.value = null
  actionError.value = ''
  user.value = storedUser()
  tickets.value = []
  notifications.value = []
  error.value = boardError.value = feedError.value = ''
  editing.value = null
  form.value = blank()
  load()
}

async function login(event) {
  if (!(await event).valid || busy.value) return
  busy.value = true
  error.value = ''
  try {
    if (mode.value === 'register') await authApi.register(auth.value)
    const result = await authApi.login({ username: auth.value.username, password: auth.value.password })
    localStorage.setItem('helpdesk_access_token', result.accessToken)
    localStorage.setItem('helpdesk_user', JSON.stringify(result.user))
    auth.value.password = ''
    sessionChanged()
  } catch (e) { error.value = e.message } finally { busy.value = false }
}

async function save(event) {
  if (!(await event).valid || busy.value) return
  busy.value = true
  actionError.value = ''
  const account = user.value
  try {
    const data = { ...form.value, dueDate: form.value.dueDate || null }
    const saved = editing.value ? await ticketApi.update(editing.value, data) : await ticketApi.create(data)
    if (account !== user.value) return
    ++revision
    tickets.value = [saved, ...tickets.value.filter(t => t.id !== saved.id)]
    showEditor.value = false
    editing.value = null
    form.value = blank()
    load()
  } catch (e) { if (account === user.value) actionError.value = e.message } finally { busy.value = false }
}

function edit(ticket) {
  editing.value = ticket?.id ?? null
  form.value = { ...blank(), ...ticket, dueDate: ticket?.dueDate || '' }
  actionError.value = ''
  showEditor.value = true
}

async function remove() {
  const ticket = deleteTarget.value
  if (!ticket || busy.value) return
  busy.value = true
  actionError.value = ''
  const account = user.value
  try {
    await ticketApi.remove(ticket.id)
    if (account !== user.value) return
    ++revision
    deleteTarget.value = null
    tickets.value = tickets.value.filter(t => t.id !== ticket.id)
    load()
  } catch (e) { if (account === user.value) actionError.value = e.message } finally { busy.value = false }
}

function toggle() {
  const next = theme.global.name.value === 'dark' ? 'light' : 'dark'
  theme.change(next)
  localStorage.setItem('helpdesk_theme', next)
}

function logout() {
  localStorage.removeItem('helpdesk_access_token')
  localStorage.removeItem('helpdesk_user')
  sessionChanged()
}

function syncSession(event) {
  if (event.key === 'helpdesk_user' || event.key === null) sessionChanged()
}

function refreshVisible() {
  if (!document.hidden && !loading) load()
}
onMounted(() => {
  load()
  timer = window.setInterval(refreshVisible, 5000)
  window.addEventListener('storage', syncSession)
  document.addEventListener('visibilitychange', refreshVisible)
})
onUnmounted(() => {
  ++revision
  clearInterval(timer)
  window.removeEventListener('storage', syncSession)
  document.removeEventListener('visibilitychange', refreshVisible)
})
</script>

<template>
  <v-app>
    <v-app-bar flat border="b" color="surface" height="64" class="px-2 px-sm-5">
      <v-avatar rounded="lg" color="primary" size="36"><v-icon :icon="mdiHeadset" size="22" /></v-avatar>
      <span class="brand ml-3">Enterprise Helpdesk</span>
      <v-spacer />
      <v-btn v-if="user" :prepend-icon="mdiBellOutline" aria-label="Notifications"
        class="feed-button" @click="showFeed = !showFeed">Notifications</v-btn>
      <v-btn :icon="theme.global.name.value === 'dark' ? mdiWeatherSunny : mdiMoonWaningCrescent"
        :aria-label="theme.global.name.value === 'dark' ? 'Light mode' : 'Dark mode'"
        :title="theme.global.name.value === 'dark' ? 'Light mode' : 'Dark mode'" @click="toggle" />
      <v-btn v-if="user" :icon="mdiLogout" aria-label="Sign out" title="Sign out" @click="logout" />
    </v-app-bar>

    <v-navigation-drawer v-if="user" v-model="showFeed" temporary location="right" width="380"
      aria-label="Ticket notifications" :inert="!showFeed" :aria-hidden="!showFeed" class="feed-drawer">
      <div class="d-flex align-center pa-4">
        <h2 class="text-h6">Notifications</h2><v-spacer />
        <v-btn :icon="mdiClose" aria-label="Close notifications" @click="showFeed = false" />
      </div>
      <v-divider />
      <v-alert v-if="feedError" type="warning" variant="tonal" class="ma-4">{{ feedError }}</v-alert>
      <p v-else-if="!notifications.length" class="pa-5 text-medium-emphasis">No ticket updates yet.</p>
      <v-list v-if="notifications.length" lines="two">
        <v-list-item v-for="item in notifications" :key="item.id"
          :title="item.title + ' · ' + nice(item.action)" :subtitle="new Date(item.occurredAt).toLocaleString()" />
      </v-list>
    </v-navigation-drawer>

    <v-main>
      <div v-if="!user" class="login-layout">
        <v-card class="auth-card pa-6 pa-sm-9" max-width="440" width="100%">
          <h1 class="text-h4 font-weight-bold mb-6">{{ mode === 'login' ? 'Sign in' : 'Create account' }}</h1>
          <v-form :key="mode" class="d-flex flex-column ga-4" @submit.prevent="login">
            <v-text-field v-model="auth.username" label="Username" autocomplete="username" :rules="[required]" />
            <v-text-field v-if="mode === 'register'" v-model="auth.email" label="Email" type="email"
              autocomplete="email" :rules="[emailRule]" />
            <v-text-field v-model="auth.password" label="Password" type="password"
              :autocomplete="mode === 'register' ? 'new-password' : 'current-password'" :rules="[required, passwordRule]" />
            <v-alert v-if="error" type="error" variant="tonal">{{ error }}</v-alert>
            <v-btn type="submit" size="large" color="primary" variant="flat" :loading="busy">
              {{ mode === 'login' ? 'Sign in' : 'Register' }}
            </v-btn>
          </v-form>
          <v-btn block color="primary" class="mt-3" :disabled="busy"
            @click="mode = mode === 'login' ? 'register' : 'login'; error = ''">
            {{ mode === 'login' ? 'Create account' : 'Sign in instead' }}
          </v-btn>
        </v-card>
      </div>

      <v-container v-else fluid class="workspace px-4 px-sm-7 py-8">
        <header class="board-header mb-6">
          <div><h1 class="text-h4 font-weight-bold">Helpdesk workspace</h1>
            <p class="text-body-2 text-medium-emphasis mt-1">{{ user.email }}</p></div>
          <div class="d-flex align-center ga-2">
            <v-btn :icon="mdiRefresh" aria-label="Refresh" title="Refresh" @click="load" />
            <v-btn color="primary" variant="flat" :prepend-icon="mdiPlus" @click="edit()">Create issue</v-btn>
          </div>
        </header>
        <v-alert v-if="boardError" type="warning" variant="tonal" class="mb-4">{{ boardError }}</v-alert>
        <v-row>
          <v-col v-for="column in columns" :key="column.status" cols="12" sm="6" lg="3">
            <section class="lane" :aria-label="nice(column.status)">
              <header class="d-flex align-center ga-2 mb-4">
                <v-icon :icon="statusIcons[column.status]" :color="statusColors[column.status]" size="20" />
                <h2 class="text-subtitle-1 font-weight-bold">{{ nice(column.status) }}</h2>
                <v-chip size="x-small" variant="tonal">{{ column.tickets.length }}</v-chip>
              </header>
              <v-card v-for="ticket in column.tickets" :key="ticket.id" tag="article" class="mb-3 ticket-card">
                <v-card-text class="pb-1">
                  <div class="d-flex align-center flex-wrap ga-2 mb-3">
                    <v-chip size="small" :color="priorityColors[ticket.priority]">{{ nice(ticket.priority || 'MEDIUM') }}</v-chip>
                    <span v-if="ticket.department" class="text-caption">{{ ticket.department }}</span>
                  </div>
                  <h3 class="text-subtitle-1 font-weight-bold">{{ ticket.title }}</h3>
                  <p v-if="ticket.description" class="text-body-2 mt-1">{{ ticket.description }}</p>
                  <div class="text-caption text-medium-emphasis mt-3">
                    <v-icon :icon="mdiAccountOutline" size="15" /> {{ ticket.assignedTo || 'Unassigned' }}
                    <span v-if="ticket.dueDate" class="ml-2"><v-icon :icon="mdiCalendarOutline" size="15" /> {{ ticket.dueDate }}</span>
                  </div>
                </v-card-text>
                <v-card-actions>
                  <v-btn size="small" color="primary" @click="edit(ticket)">Edit</v-btn>
                  <v-btn size="small" color="error" @click="deleteTarget = ticket; actionError = ''">Delete</v-btn>
                </v-card-actions>
              </v-card>
              <p v-if="!column.tickets.length" class="empty-lane text-body-2 text-medium-emphasis">No issues</p>
            </section>
          </v-col>
        </v-row>
      </v-container>
    </v-main>

    <v-dialog v-model="showEditor" max-width="620" :persistent="busy" aria-labelledby="editor-title">
      <v-card v-if="showEditor" class="pa-5 pa-sm-7">
        <h2 id="editor-title" class="text-h5 font-weight-bold mb-5">{{ editing ? 'Edit issue' : 'Create issue' }}</h2>
        <v-form class="d-flex flex-column ga-4" @submit.prevent="save">
          <v-text-field v-model="form.title" label="Title" :rules="[required]" maxlength="100" autofocus />
          <v-textarea v-model="form.description" label="Description" rows="2" maxlength="255" auto-grow />
          <div class="field-grid">
            <v-text-field v-model="form.department" label="Department" maxlength="100" />
            <v-text-field v-model="form.assignedTo" label="Assign to" maxlength="120" />
            <v-text-field v-model="form.dueDate" label="Due date" type="date" />
            <v-select v-model="form.priority" label="Priority" :items="priorityOptions" />
            <v-select v-if="editing" v-model="form.status" label="Status" :items="statusOptions" />
          </div>
          <v-alert v-if="actionError" type="error" variant="tonal">{{ actionError }}</v-alert>
          <div class="d-flex justify-end ga-2">
            <v-btn :disabled="busy" @click="showEditor = false">Cancel</v-btn>
            <v-btn type="submit" color="primary" variant="flat" :loading="busy">{{ editing ? 'Save' : 'Create issue' }}</v-btn>
          </div>
        </v-form>
      </v-card>
    </v-dialog>
    <v-dialog :model-value="!!deleteTarget" max-width="400" :persistent="busy"
      aria-labelledby="delete-title" @update:model-value="value => { if (!value) deleteTarget = null }">
      <v-card v-if="deleteTarget" class="pa-6">
        <h2 id="delete-title" class="text-h6 mb-3">Delete this issue?</h2>
        <p class="mb-4">{{ deleteTarget.title }}</p>
        <v-alert v-if="actionError" type="error" variant="tonal">{{ actionError }}</v-alert>
        <div class="d-flex justify-end ga-2">
          <v-btn :disabled="busy" @click="deleteTarget = null">Cancel</v-btn>
          <v-btn color="error" variant="flat" :loading="busy" @click="remove">Delete</v-btn>
        </div>
      </v-card>
    </v-dialog>
  </v-app>
</template>
