<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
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
const theme = ref(localStorage.getItem('helpdesk_theme') || 'light')
const mode = ref('login')
const auth = ref({ username: '', email: '', password: '' })
const editing = ref(null)
const form = ref(blank())
const columns = computed(() => statuses.map(status => ({ status, tickets: tickets.value.filter(t => t.status === status) })))
const nice = value => value.replace('_', ' ').toLowerCase().replace(/\b\w/g, c => c.toUpperCase())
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
  user.value = storedUser()
  tickets.value = []
  notifications.value = []
  error.value = boardError.value = feedError.value = ''
  editing.value = null
  form.value = blank()
  load()
}

async function login() {
  error.value = ''
  try {
    if (mode.value === 'register') await authApi.register(auth.value)
    const result = await authApi.login({ username: auth.value.username, password: auth.value.password })
    localStorage.setItem('helpdesk_access_token', result.accessToken)
    localStorage.setItem('helpdesk_user', JSON.stringify(result.user))
    auth.value.password = ''
    sessionChanged()
  } catch (e) { error.value = e.message }
}

async function save() {
  error.value = ''
  const account = user.value
  try {
    const data = { ...form.value, dueDate: form.value.dueDate || null }
    const saved = editing.value ? await ticketApi.update(editing.value, data) : await ticketApi.create(data)
    if (account !== user.value) return
    ++revision
    tickets.value = [saved, ...tickets.value.filter(t => t.id !== saved.id)]
    editing.value = null
    form.value = blank()
    load()
  } catch (e) { if (account === user.value) error.value = e.message }
}

function edit(ticket) {
  editing.value = ticket.id
  form.value = { ...blank(), ...ticket, dueDate: ticket.dueDate || '' }
}

async function remove(ticket) {
  if (!confirm('Delete ' + ticket.title + '?')) return
  const account = user.value
  try {
    await ticketApi.remove(ticket.id)
    if (account !== user.value) return
    ++revision
    tickets.value = tickets.value.filter(t => t.id !== ticket.id)
    load()
  } catch (e) { if (account === user.value) error.value = e.message }
}

function toggle() {
  theme.value = theme.value === 'dark' ? 'light' : 'dark'
  localStorage.setItem('helpdesk_theme', theme.value)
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
  <div class="app" :data-theme="theme">
    <main v-if="!user" class="login">
      <section>
        <p class="eyebrow">ENTERPRISE HELPDESK</p>
        <h1>{{ mode === 'login' ? 'Welcome back' : 'Create account' }}</h1>
        <form @submit.prevent="login"><input v-model="auth.username" autocomplete="username" required placeholder="Username"><input v-if="mode === 'register'" v-model="auth.email" type="email" required placeholder="Email"><input
            v-model="auth.password" type="password" minlength="8" required
            placeholder="Password"><button>{{ mode === 'login' ? 'Sign in' : 'Register' }}</button></form><button class="link"
          @click="mode = mode === 'login' ? 'register' : 'login'">{{ mode === 'login' ? 'Create account' : 'Sign in instead' }}</button>
        <p class="error">{{ error }}</p>
      </section>
    </main>
    <main v-else class="shell">
      <header>
        <div>
          <p class="eyebrow">PROJECT BOARD</p>
          <h1>Helpdesk workspace</h1><small>{{ user.email }}</small>
        </div>
        <div class="actions"><button class="secondary" @click="toggle">{{ theme === 'dark' ? 'Light mode' : 'Dark mode' }}</button><button class="secondary" @click="load">Refresh</button><button class="secondary"
            @click="logout">Sign out</button></div>
      </header>
      <details class="notifications" open>
        <summary>Notifications</summary>
        <p v-if="feedError" role="status">{{ feedError }}</p>
        <p v-else-if="!notifications.length">No ticket updates yet.</p>
        <ul v-if="notifications.length">
          <li v-for="item in notifications" :key="item.id">
            <span>{{ item.title }} · {{ nice(item.action) }}</span>
            <time :datetime="item.occurredAt">{{ new Date(item.occurredAt).toLocaleString() }}</time>
          </li>
        </ul>
      </details>
      <section class="composer">
        <h2>{{ editing ? 'Edit issue' : 'Create issue' }}</h2>
        <form @submit.prevent="save"><input v-model="form.title" required maxlength="100"
            placeholder="What needs to be done?"><input v-model="form.department" placeholder="Department"><input
            v-model="form.assignedTo" placeholder="Assign to"><input v-model="form.dueDate" type="date"><select
            v-model="form.priority">
            <option v-for="p in priorities" :key="p">{{ p }}</option>
          </select><select v-if="editing" v-model="form.status">
            <option v-for="s in statuses" :key="s">{{ s }}</option>
          </select><textarea v-model="form.description"
            placeholder="Description"></textarea><button>{{ editing ? 'Save' : 'Create issue' }}</button><button
            v-if="editing" type="button" class="secondary" @click="editing = null; form = blank()">Cancel</button></form>
      </section>
      <p class="error">{{ error }}</p>
      <p v-if="boardError" class="error" role="status">{{ boardError }}</p>
      <section class="board">
        <div v-for="c in columns" :key="c.status" class="column">
          <h3>{{ nice(c.status) }} <span>{{ c.tickets.length }}</span></h3>
          <article v-for="t in c.tickets" :key="t.id" class="card">
            <div class="badges"><b :class="`priority ${t.priority?.toLowerCase()}`">{{ t.priority }}</b><span>{{ t.department || 'No department' }}</span></div>
            <h4>{{ t.title }}</h4>
            <p>{{ t.description || 'No description' }}</p>
            <footer>👤 {{ t.assignedTo || 'Unassigned' }}<br>📅 {{ t.dueDate || 'No due date' }}</footer>
            <div class="actions"><button class="link" @click="edit(t)">Edit</button><button class="link danger"
                @click="remove(t)">Delete</button></div>
          </article>
          <p v-if="!c.tickets.length" class="empty">No issues</p>
        </div>
      </section>
    </main>
  </div>
</template>
