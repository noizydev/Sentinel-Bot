# Sentinel Bot Frontend — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.
> **Dependency:** Backend plan must be implemented first. Run backend on port 8080 before starting.

**Goal:** Build the React TypeScript dashboard — dark mode SaaS UI for managing Discord server subscriptions, violations, and filter settings. Use `frontend-design` skill for UI execution.

**Architecture:** Vite + React 18 + TypeScript. API calls via axios to Spring Boot backend. WebSocket via SockJS + STOMP. Component-based with custom hooks. Dark theme throughout.

**Tech Stack:** React 18, TypeScript, Vite, axios, @stomp/stompjs, sockjs-client, react-router-dom v6, Tailwind CSS.

---

## File Map

```
frontend/
├── package.json
├── vite.config.ts
├── tailwind.config.ts
├── index.html
└── src/
    ├── main.tsx
    ├── App.tsx
    ├── types/
    │   ├── auth.ts
    │   ├── server.ts
    │   └── violation.ts
    ├── services/
    │   ├── api.ts               (axios instance)
    │   ├── authService.ts
    │   ├── serverService.ts
    │   └── violationService.ts
    ├── hooks/
    │   ├── useAuth.ts
    │   ├── useServers.ts
    │   └── useViolations.ts
    ├── components/
    │   ├── layout/
    │   │   ├── Navbar.tsx
    │   │   └── Sidebar.tsx
    │   ├── ui/
    │   │   ├── Badge.tsx
    │   │   ├── Button.tsx
    │   │   ├── Card.tsx
    │   │   └── StatusIndicator.tsx
    │   └── server/
    │       ├── ServerCard.tsx
    │       └── ViolationRow.tsx
    └── pages/
        ├── LoginPage.tsx
        ├── AuthCallbackPage.tsx
        ├── ServerListPage.tsx
        ├── DashboardPage.tsx
        ├── ViolationsPage.tsx
        └── SettingsPage.tsx
```

---

## Task 1: Vite + React + TypeScript Project Setup

**Files:**
- Create: `frontend/package.json`
- Create: `frontend/vite.config.ts`
- Create: `frontend/tailwind.config.ts`
- Create: `frontend/index.html`
- Create: `frontend/src/main.tsx`

- [ ] **Step 1: Initialize project**

```bash
cd /home/noizydev/Sentinel-Bot
npm create vite@latest frontend -- --template react-ts
cd frontend
npm install
npm install axios react-router-dom @stomp/stompjs sockjs-client
npm install -D tailwindcss postcss autoprefixer @types/sockjs-client
npx tailwindcss init -p
```

- [ ] **Step 2: Configure Tailwind**

```typescript
// frontend/tailwind.config.ts
import type { Config } from 'tailwindcss'

export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  darkMode: 'class',
  theme: {
    extend: {
      colors: {
        discord: {
          blurple: '#5865F2',
          green: '#57F287',
          yellow: '#FEE75C',
          red: '#ED4245',
          dark: {
            100: '#36393f',
            200: '#2f3136',
            300: '#202225',
            400: '#18191c',
          },
        },
      },
    },
  },
  plugins: [],
} satisfies Config
```

- [ ] **Step 3: Configure Vite proxy**

```typescript
// frontend/vite.config.ts
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
})
```

- [ ] **Step 4: Set up main.tsx with dark mode class**

```tsx
// frontend/src/main.tsx
import React from 'react'
import ReactDOM from 'react-dom/client'
import App from './App.tsx'
import './index.css'

document.documentElement.classList.add('dark')

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
)
```

- [ ] **Step 5: Update index.css for dark base**

```css
/* frontend/src/index.css */
@tailwind base;
@tailwind components;
@tailwind utilities;

body {
  @apply bg-discord-dark-300 text-gray-100;
}
```

- [ ] **Step 6: Verify dev server starts**

```bash
npm run dev
```

Expected: `Local: http://localhost:5173/` with blank dark page

- [ ] **Step 7: Commit**

```bash
cd /home/noizydev/Sentinel-Bot
git add frontend/
git commit -m "feat: initialize React TypeScript frontend with Tailwind dark theme"
```

---

## Task 2: TypeScript Types and API Service

**Files:**
- Create: `src/types/auth.ts`
- Create: `src/types/server.ts`
- Create: `src/types/violation.ts`
- Create: `src/services/api.ts`
- Create: `src/services/authService.ts`
- Create: `src/services/serverService.ts`
- Create: `src/services/violationService.ts`

- [ ] **Step 1: Create TypeScript types**

```typescript
// src/types/auth.ts
export interface DiscordUser {
  id: string
  username: string
  avatar: string | null
  globalName: string | null
}

export interface AuthUser {
  scopes: string[]
  expires: string | null
  user: DiscordUser
}

export interface Token {
  accessToken: string
  tokenType: string
  expiresIn: number
  refreshToken: string
  scope: string
}
```

```typescript
// src/types/server.ts
export interface ServerResponse {
  id: string
  name: string
  iconURL: string | null
  subscribed: boolean
  ownerId: string
}

export interface SubscriptionResponse {
  id: string
  serverId: string
  startTimestamp: string
  endTimestamp: string
  active: boolean
}
```

```typescript
// src/types/violation.ts
export type ViolationType = 'MINOR' | 'MEDIUM' | 'MAJOR'

export interface Violation {
  id: string
  guildId: string
  userId: string
  reason: string
  action: number
  type: ViolationType
  timestamp: string
}
```

- [ ] **Step 2: Create axios API instance**

```typescript
// src/services/api.ts
import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('sentinel_jwt')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  (res) => res,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('sentinel_jwt')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default api
```

- [ ] **Step 3: Create auth, server, violation services**

```typescript
// src/services/authService.ts
import api from './api'
import type { AuthUser } from '../types/auth'

export const authService = {
  login: () => { window.location.href = '/api/auth/login' },
  logout: () => api.post('/auth/logout').then(() => {
    localStorage.removeItem('sentinel_jwt')
    window.location.href = '/login'
  }),
  getMe: () => api.get<{ data: AuthUser }>('/auth/me').then(r => r.data.data),
}
```

```typescript
// src/services/serverService.ts
import api from './api'
import type { ServerResponse, SubscriptionResponse } from '../types/server'

export const serverService = {
  getServers: () => api.get<{ data: ServerResponse[] }>('/servers').then(r => r.data.data),
  subscribe: (serverId: string) =>
    api.post<{ data: SubscriptionResponse }>(`/servers/${serverId}/subscribe`).then(r => r.data.data),
  getDashboard: (serverId: string) =>
    api.get<{ data: unknown }>(`/servers/${serverId}/dashboard`).then(r => r.data.data),
  getBadwords: (serverId: string) =>
    api.get<{ data: { badwords: string } }>(`/servers/${serverId}/badwords`).then(r => r.data.data),
  updateBadwords: (serverId: string, badwords: string[]) =>
    api.put(`/servers/${serverId}/badwords`, { badwords }),
  getWhitelist: (serverId: string) =>
    api.get<{ data: unknown }>(`/servers/${serverId}/whitelist`).then(r => r.data.data),
  updateWhitelist: (serverId: string, roleIds: string[], userIds: string[]) =>
    api.put(`/servers/${serverId}/whitelist`, { roleIds, userIds }),
}
```

```typescript
// src/services/violationService.ts
import api from './api'
import type { Violation } from '../types/violation'

export const violationService = {
  getAll: (guildId: string) =>
    api.get<{ data: Violation[] }>(`/violations/${guildId}`).then(r => r.data.data),
  remove: (guildId: string, id: string) =>
    api.delete(`/violations/${guildId}/${id}`),
}
```

- [ ] **Step 4: Commit**

```bash
git add frontend/src/types/ frontend/src/services/
git commit -m "feat: add TypeScript types and API service layer"
```

---

## Task 3: Custom Hooks

**Files:**
- Create: `src/hooks/useAuth.ts`
- Create: `src/hooks/useServers.ts`
- Create: `src/hooks/useViolations.ts`

- [ ] **Step 1: Create useAuth hook**

```typescript
// src/hooks/useAuth.ts
import { useState, useEffect } from 'react'
import { authService } from '../services/authService'
import type { AuthUser } from '../types/auth'

export function useAuth() {
  const [user, setUser] = useState<AuthUser | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const token = localStorage.getItem('sentinel_jwt')
    if (!token) { setLoading(false); return }
    authService.getMe()
      .then(setUser)
      .catch(() => localStorage.removeItem('sentinel_jwt'))
      .finally(() => setLoading(false))
  }, [])

  return { user, loading, isAuthenticated: !!user }
}
```

- [ ] **Step 2: Create useServers hook**

```typescript
// src/hooks/useServers.ts
import { useState, useEffect } from 'react'
import { serverService } from '../services/serverService'
import type { ServerResponse } from '../types/server'

export function useServers() {
  const [servers, setServers] = useState<ServerResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    serverService.getServers()
      .then(setServers)
      .catch(e => setError(e.message))
      .finally(() => setLoading(false))
  }, [])

  const subscribe = async (serverId: string) => {
    await serverService.subscribe(serverId)
    setServers(prev => prev.map(s =>
      s.id === serverId ? { ...s, subscribed: true } : s
    ))
  }

  return { servers, loading, error, subscribe }
}
```

- [ ] **Step 3: Create useViolations hook with WebSocket**

```typescript
// src/hooks/useViolations.ts
import { useState, useEffect } from 'react'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { violationService } from '../services/violationService'
import type { Violation } from '../types/violation'

export function useViolations(guildId: string) {
  const [violations, setViolations] = useState<Violation[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    violationService.getAll(guildId).then(setViolations).finally(() => setLoading(false))

    const client = new Client({
      webSocketFactory: () => new SockJS('/api/ws'),
      onConnect: () => {
        client.subscribe('/topic/violations', (msg) => {
          const updated = JSON.parse(msg.body)
          if (Array.isArray(updated)) setViolations(updated)
          else setViolations(prev => [updated, ...prev])
        })
      },
    })
    client.activate()
    return () => { client.deactivate() }
  }, [guildId])

  const remove = async (id: string) => {
    await violationService.remove(guildId, id)
    setViolations(prev => prev.filter(v => v.id !== id))
  }

  return { violations, loading, remove }
}
```

- [ ] **Step 4: Commit**

```bash
git add frontend/src/hooks/
git commit -m "feat: add useAuth, useServers, useViolations hooks"
```

---

## Task 4: UI Components

**Files:**
- Create: `src/components/ui/Badge.tsx`
- Create: `src/components/ui/Button.tsx`
- Create: `src/components/ui/Card.tsx`
- Create: `src/components/layout/Navbar.tsx`
- Create: `src/components/server/ServerCard.tsx`
- Create: `src/components/server/ViolationRow.tsx`

- [ ] **Step 1: Create base UI components**

```tsx
// src/components/ui/Badge.tsx
type BadgeVariant = 'success' | 'warning' | 'danger' | 'info'

const variantClasses: Record<BadgeVariant, string> = {
  success: 'bg-discord-green/20 text-discord-green',
  warning: 'bg-discord-yellow/20 text-discord-yellow',
  danger: 'bg-discord-red/20 text-discord-red',
  info: 'bg-discord-blurple/20 text-discord-blurple',
}

export function Badge({ children, variant = 'info' }: { children: React.ReactNode; variant?: BadgeVariant }) {
  return (
    <span className={`px-2 py-0.5 rounded-full text-xs font-semibold ${variantClasses[variant]}`}>
      {children}
    </span>
  )
}
```

```tsx
// src/components/ui/Button.tsx
interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'danger' | 'ghost'
  loading?: boolean
}

const variants = {
  primary: 'bg-discord-blurple hover:bg-discord-blurple/80 text-white',
  danger: 'bg-discord-red hover:bg-discord-red/80 text-white',
  ghost: 'bg-transparent hover:bg-white/10 text-gray-300',
}

export function Button({ children, variant = 'primary', loading, className = '', ...props }: ButtonProps) {
  return (
    <button
      className={`px-4 py-2 rounded-md font-medium transition-colors disabled:opacity-50 disabled:cursor-not-allowed ${variants[variant]} ${className}`}
      disabled={loading || props.disabled}
      {...props}
    >
      {loading ? 'Loading...' : children}
    </button>
  )
}
```

```tsx
// src/components/ui/Card.tsx
export function Card({ children, className = '' }: { children: React.ReactNode; className?: string }) {
  return (
    <div className={`bg-discord-dark-200 rounded-lg border border-white/5 p-4 ${className}`}>
      {children}
    </div>
  )
}
```

- [ ] **Step 2: Create Navbar**

```tsx
// src/components/layout/Navbar.tsx
import { useAuth } from '../../hooks/useAuth'
import { authService } from '../../services/authService'

export function Navbar() {
  const { user } = useAuth()

  return (
    <nav className="bg-discord-dark-400 border-b border-white/5 px-6 py-3 flex items-center justify-between">
      <div className="flex items-center gap-3">
        <div className="w-8 h-8 rounded-full bg-discord-blurple flex items-center justify-center text-sm font-bold">
          S
        </div>
        <span className="font-semibold text-white">Sentinel Bot</span>
      </div>
      {user && (
        <div className="flex items-center gap-4">
          <span className="text-sm text-gray-400">{user.user.username}</span>
          <button
            onClick={authService.logout}
            className="text-sm text-gray-400 hover:text-white transition-colors"
          >
            Logout
          </button>
        </div>
      )}
    </nav>
  )
}
```

- [ ] **Step 3: Create ServerCard and ViolationRow**

```tsx
// src/components/server/ServerCard.tsx
import type { ServerResponse } from '../../types/server'
import { Badge } from '../ui/Badge'
import { Button } from '../ui/Button'
import { Card } from '../ui/Card'

interface ServerCardProps {
  server: ServerResponse
  onSubscribe?: (id: string) => void
  onManage?: (id: string) => void
}

export function ServerCard({ server, onSubscribe, onManage }: ServerCardProps) {
  return (
    <Card className="flex items-center gap-4 hover:border-discord-blurple/30 transition-colors">
      <div className="w-12 h-12 rounded-full bg-discord-dark-100 flex items-center justify-center overflow-hidden shrink-0">
        {server.iconURL
          ? <img src={server.iconURL} alt={server.name} className="w-full h-full object-cover" />
          : <span className="text-lg font-bold">{server.name[0]}</span>
        }
      </div>
      <div className="flex-1 min-w-0">
        <p className="font-semibold text-white truncate">{server.name}</p>
        <p className="text-xs text-gray-400 truncate">{server.id}</p>
      </div>
      <div className="flex items-center gap-2 shrink-0">
        <Badge variant={server.subscribed ? 'success' : 'warning'}>
          {server.subscribed ? 'Active' : 'No Plan'}
        </Badge>
        {server.subscribed
          ? <Button variant="ghost" onClick={() => onManage?.(server.id)}>Manage</Button>
          : <Button onClick={() => onSubscribe?.(server.id)}>Subscribe</Button>
        }
      </div>
    </Card>
  )
}
```

```tsx
// src/components/server/ViolationRow.tsx
import type { Violation, ViolationType } from '../../types/violation'
import { Badge } from '../ui/Badge'
import { Button } from '../ui/Button'

const typeBadge: Record<ViolationType, 'warning' | 'danger' | 'info'> = {
  MINOR: 'info',
  MEDIUM: 'warning',
  MAJOR: 'danger',
}

interface ViolationRowProps {
  violation: Violation
  onRemove?: (id: string) => void
}

export function ViolationRow({ violation, onRemove }: ViolationRowProps) {
  return (
    <div className="flex items-center gap-4 py-3 border-b border-white/5 last:border-0">
      <Badge variant={typeBadge[violation.type]}>{violation.type}</Badge>
      <div className="flex-1 min-w-0">
        <p className="text-sm text-white truncate">{violation.reason}</p>
        <p className="text-xs text-gray-400">User: {violation.userId}</p>
      </div>
      <span className="text-xs text-gray-500 shrink-0">
        {new Date(violation.timestamp).toLocaleDateString()}
      </span>
      <Button variant="danger" onClick={() => onRemove?.(violation.id)}
        className="text-xs py-1 px-2">
        Remove
      </Button>
    </div>
  )
}
```

- [ ] **Step 4: Commit**

```bash
git add frontend/src/components/
git commit -m "feat: add UI components (Badge, Button, Card, Navbar, ServerCard, ViolationRow)"
```

---

## Task 5: Pages

**Files:**
- Create: `src/pages/LoginPage.tsx`
- Create: `src/pages/AuthCallbackPage.tsx`
- Create: `src/pages/ServerListPage.tsx`
- Create: `src/pages/DashboardPage.tsx`
- Create: `src/pages/ViolationsPage.tsx`
- Create: `src/pages/SettingsPage.tsx`
- Create: `src/App.tsx`

- [ ] **Step 1: Create LoginPage**

```tsx
// src/pages/LoginPage.tsx
import { authService } from '../services/authService'
import { Button } from '../components/ui/Button'

export function LoginPage() {
  return (
    <div className="min-h-screen bg-discord-dark-300 flex items-center justify-center">
      <div className="bg-discord-dark-200 rounded-2xl p-10 text-center max-w-sm w-full border border-white/5">
        <div className="w-16 h-16 rounded-full bg-discord-blurple mx-auto mb-6 flex items-center justify-center text-2xl font-bold">
          S
        </div>
        <h1 className="text-2xl font-bold text-white mb-2">Sentinel Bot</h1>
        <p className="text-gray-400 mb-8 text-sm">
          Discord Security as a Service. Protect your server with intelligent moderation.
        </p>
        <Button className="w-full" onClick={authService.login}>
          Login with Discord
        </Button>
      </div>
    </div>
  )
}
```

- [ ] **Step 2: Create AuthCallbackPage**

```tsx
// src/pages/AuthCallbackPage.tsx
import { useEffect } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'

export function AuthCallbackPage() {
  const [params] = useSearchParams()
  const navigate = useNavigate()

  useEffect(() => {
    const token = params.get('token')
    if (token) {
      localStorage.setItem('sentinel_jwt', token)
      navigate('/servers')
    } else {
      navigate('/login')
    }
  }, [params, navigate])

  return (
    <div className="min-h-screen bg-discord-dark-300 flex items-center justify-center">
      <p className="text-gray-400">Authenticating...</p>
    </div>
  )
}
```

- [ ] **Step 3: Create ServerListPage**

```tsx
// src/pages/ServerListPage.tsx
import { useNavigate } from 'react-router-dom'
import { useServers } from '../hooks/useServers'
import { Navbar } from '../components/layout/Navbar'
import { ServerCard } from '../components/server/ServerCard'

export function ServerListPage() {
  const { servers, loading, subscribe } = useServers()
  const navigate = useNavigate()

  if (loading) return <div className="min-h-screen bg-discord-dark-300 flex items-center justify-center text-gray-400">Loading servers...</div>

  return (
    <div className="min-h-screen bg-discord-dark-300">
      <Navbar />
      <div className="max-w-3xl mx-auto px-6 py-10">
        <h1 className="text-2xl font-bold text-white mb-2">Your Servers</h1>
        <p className="text-gray-400 mb-6 text-sm">Select a server to manage Sentinel Bot protection.</p>
        <div className="flex flex-col gap-3">
          {servers.map(server => (
            <ServerCard
              key={server.id}
              server={server}
              onSubscribe={subscribe}
              onManage={(id) => navigate(`/dashboard/${id}`)}
            />
          ))}
          {servers.length === 0 && (
            <p className="text-center text-gray-500 py-12">No Discord servers found.</p>
          )}
        </div>
      </div>
    </div>
  )
}
```

- [ ] **Step 4: Create DashboardPage**

```tsx
// src/pages/DashboardPage.tsx
import { useParams, Link } from 'react-router-dom'
import { Navbar } from '../components/layout/Navbar'
import { Card } from '../components/ui/Card'

export function DashboardPage() {
  const { serverId } = useParams<{ serverId: string }>()

  return (
    <div className="min-h-screen bg-discord-dark-300">
      <Navbar />
      <div className="max-w-4xl mx-auto px-6 py-10">
        <h1 className="text-2xl font-bold text-white mb-6">Server Dashboard</h1>
        <div className="grid grid-cols-2 gap-4">
          <Link to={`/dashboard/${serverId}/violations`}>
            <Card className="hover:border-discord-blurple/40 transition-colors cursor-pointer">
              <h3 className="font-semibold text-white mb-1">Violations</h3>
              <p className="text-sm text-gray-400">View and manage member violations</p>
            </Card>
          </Link>
          <Link to={`/dashboard/${serverId}/settings`}>
            <Card className="hover:border-discord-blurple/40 transition-colors cursor-pointer">
              <h3 className="font-semibold text-white mb-1">Settings</h3>
              <p className="text-sm text-gray-400">Configure filters and whitelist</p>
            </Card>
          </Link>
        </div>
      </div>
    </div>
  )
}
```

- [ ] **Step 5: Create ViolationsPage**

```tsx
// src/pages/ViolationsPage.tsx
import { useParams } from 'react-router-dom'
import { useViolations } from '../hooks/useViolations'
import { Navbar } from '../components/layout/Navbar'
import { Card } from '../components/ui/Card'
import { ViolationRow } from '../components/server/ViolationRow'

export function ViolationsPage() {
  const { serverId } = useParams<{ serverId: string }>()
  const { violations, loading, remove } = useViolations(serverId!)

  return (
    <div className="min-h-screen bg-discord-dark-300">
      <Navbar />
      <div className="max-w-4xl mx-auto px-6 py-10">
        <h1 className="text-2xl font-bold text-white mb-6">Violations</h1>
        <Card>
          {loading && <p className="text-gray-400 text-center py-6">Loading...</p>}
          {!loading && violations.length === 0 && (
            <p className="text-gray-500 text-center py-6">No violations recorded.</p>
          )}
          {violations.map(v => (
            <ViolationRow key={v.id} violation={v} onRemove={remove} />
          ))}
        </Card>
      </div>
    </div>
  )
}
```

- [ ] **Step 6: Create SettingsPage**

```tsx
// src/pages/SettingsPage.tsx
import { useState } from 'react'
import { useParams } from 'react-router-dom'
import { Navbar } from '../components/layout/Navbar'
import { Card } from '../components/ui/Card'
import { Button } from '../components/ui/Button'
import { serverService } from '../services/serverService'

export function SettingsPage() {
  const { serverId } = useParams<{ serverId: string }>()
  const [badword, setBadword] = useState('')
  const [badwords, setBadwords] = useState<string[]>([])
  const [saving, setSaving] = useState(false)

  const addBadword = () => {
    if (badword.trim()) {
      setBadwords(prev => [...prev, badword.trim()])
      setBadword('')
    }
  }

  const saveBadwords = async () => {
    setSaving(true)
    await serverService.updateBadwords(serverId!, badwords)
    setSaving(false)
  }

  return (
    <div className="min-h-screen bg-discord-dark-300">
      <Navbar />
      <div className="max-w-3xl mx-auto px-6 py-10 flex flex-col gap-6">
        <h1 className="text-2xl font-bold text-white">Settings — {serverId}</h1>

        <Card>
          <h2 className="font-semibold text-white mb-3">Badwords Filter</h2>
          <div className="flex gap-2 mb-3">
            <input
              value={badword}
              onChange={e => setBadword(e.target.value)}
              onKeyDown={e => e.key === 'Enter' && addBadword()}
              placeholder="Add a banned word..."
              className="flex-1 bg-discord-dark-100 rounded-md px-3 py-2 text-sm text-white placeholder-gray-500 border border-white/10 focus:border-discord-blurple focus:outline-none"
            />
            <Button onClick={addBadword}>Add</Button>
          </div>
          <div className="flex flex-wrap gap-2 mb-4">
            {badwords.map(w => (
              <span key={w}
                className="bg-discord-red/20 text-discord-red text-xs px-2 py-1 rounded cursor-pointer hover:bg-discord-red/30"
                onClick={() => setBadwords(prev => prev.filter(x => x !== w))}>
                {w} ×
              </span>
            ))}
          </div>
          <Button onClick={saveBadwords} loading={saving}>Save Badwords</Button>
        </Card>
      </div>
    </div>
  )
}
```

- [ ] **Step 7: Create App.tsx with routes**

```tsx
// src/App.tsx
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { LoginPage } from './pages/LoginPage'
import { AuthCallbackPage } from './pages/AuthCallbackPage'
import { ServerListPage } from './pages/ServerListPage'
import { DashboardPage } from './pages/DashboardPage'
import { ViolationsPage } from './pages/ViolationsPage'
import { SettingsPage } from './pages/SettingsPage'

function PrivateRoute({ children }: { children: React.ReactNode }) {
  const token = localStorage.getItem('sentinel_jwt')
  return token ? <>{children}</> : <Navigate to="/login" replace />
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/auth/callback" element={<AuthCallbackPage />} />
        <Route path="/servers" element={<PrivateRoute><ServerListPage /></PrivateRoute>} />
        <Route path="/dashboard/:serverId" element={<PrivateRoute><DashboardPage /></PrivateRoute>} />
        <Route path="/dashboard/:serverId/violations" element={<PrivateRoute><ViolationsPage /></PrivateRoute>} />
        <Route path="/dashboard/:serverId/settings" element={<PrivateRoute><SettingsPage /></PrivateRoute>} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </BrowserRouter>
  )
}
```

- [ ] **Step 8: Build and verify no TypeScript errors**

```bash
cd frontend
npm run build
```

Expected: `dist/` created, no TypeScript errors

- [ ] **Step 9: Commit**

```bash
cd /home/noizydev/Sentinel-Bot
git add frontend/src/
git commit -m "feat: add all frontend pages (Login, Servers, Dashboard, Violations, Settings)"
```
