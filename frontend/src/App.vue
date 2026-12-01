<script setup>
import { computed, onMounted, ref } from 'vue'; import { authApi } from './services/authApi'; import { ticketApi } from './services/ticketApi';
const user = ref(JSON.parse(localStorage.getItem('helpdesk_user') || 'null')), tickets = ref([]), error = ref(''), theme = ref(localStorage.getItem('helpdesk_theme') || 'light'), mode = ref('login'), auth = ref({ email: '', password: '' }), editing = ref(null); const statuses = ['OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'], priorities = ['LOW', 'MEDIUM', 'HIGH', 'URGENT']; const blank = () => ({ title: '', description: '', department: '', assignedTo: '', dueDate: '', priority: 'MEDIUM', status: 'OPEN' }), form = ref(blank()); const columns = computed(() => statuses.map(status => ({ status, tickets: tickets.value.filter(t => t.status === status) }))); const nice = x => x.replace('_', ' ').toLowerCase().replace(/\b\w/g, c => c.toUpperCase());
async function load() { try { tickets.value = await ticketApi.list() } catch (e) { error.value = e.message } } async function login() { try { const r = mode.value === 'login' ? await authApi.login(auth.value) : await authApi.register(auth.value); localStorage.setItem('helpdesk_access_token', r.accessToken); localStorage.setItem('helpdesk_user', JSON.stringify(r.user)); user.value = r.user; load() } catch (e) { error.value = e.message } } async function save() { try { const d = { ...form.value, dueDate: form.value.dueDate || null }; const r = editing.value ? await ticketApi.update(editing.value, d) : await ticketApi.create(d); const i = tickets.value.findIndex(t => t.id === r.id); i < 0 ? tickets.value.unshift(r) : tickets.value[i] = r; editing.value = null; form.value = blank() } catch (e) { error.value = e.message } } function edit(t) { editing.value = t.id; form.value = { ...blank(), ...t, dueDate: t.dueDate || '' } } async function remove(t) { if (confirm(`Delete ${t.title}?`)) { await ticketApi.remove(t.id); tickets.value = tickets.value.filter(x => x.id !== t.id) } } function toggle() { theme.value = theme.value === 'dark' ? 'light' : 'dark'; localStorage.setItem('helpdesk_theme', theme.value) } function logout() { localStorage.clear(); user.value = null } onMounted(() => user.value && load())
</script>
<template>
  <div class="app" :data-theme="theme">
    <main v-if="!user" class="login">
      <section>
        <p class="eyebrow">ENTERPRISE HELPDESK</p>
        <h1>{{ mode === 'login' ? 'Welcome back' : 'Create account' }}</h1>
        <form @submit.prevent="login"><input v-model="auth.email" type="email" required placeholder="Email"><input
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
      <section class="composer">
        <h2>{{ editing ? 'Edit issue' : 'Create issue' }}</h2>
        <form @submit.prevent="save"><input v-model="form.title" required maxlength="100"
            placeholder="What needs to be done?"><input v-model="form.department" placeholder="Department"><input
            v-model="form.assignedTo" placeholder="Assign to"><input v-model="form.dueDate" type="date"><select
            v-model="form.priority">
            <option v-for="p in priorities" :key="p">{{ p }}</option>
          </select><select v-model="form.status">
            <option v-for="s in statuses" :key="s">{{ s }}</option>
          </select><textarea v-model="form.description"
            placeholder="Description"></textarea><button>{{ editing ? 'Save' : 'Create issue' }}</button><button
            v-if="editing" type="button" class="secondary" @click="editing = null; form = blank()">Cancel</button></form>
      </section>
      <p class="error">{{ error }}</p>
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
