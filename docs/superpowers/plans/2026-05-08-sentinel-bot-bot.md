# Sentinel Bot Discord.js — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.
> **Dependency:** Backend plan must be implemented first (bot calls backend APIs).

**Goal:** Build the Discord.js bot that listens to Discord events and delegates all moderation decisions to the Spring Boot backend API.

**Architecture:** Discord.js event listeners receive messages → call backend `/bot/filter/evaluate` → if violation, call backend `/bot/violation/{guildId}` → execute action on Discord based on backend response.

**Tech Stack:** Node.js 18+, Discord.js v14, axios, TypeScript, ts-node.

---

## File Map

```
bot/
├── package.json
├── tsconfig.json
├── .env.example
└── src/
    ├── index.ts               (bot entry point)
    ├── api/
    │   └── backendClient.ts   (axios HTTP client to Spring Boot)
    ├── events/
    │   ├── messageCreate.ts   (main moderation handler)
    │   ├── guildMemberAdd.ts  (new member events)
    │   └── ready.ts           (bot startup)
    └── utils/
        └── logger.ts
```

---

## Task 1: Bot Project Setup

**Files:**
- Create: `bot/package.json`
- Create: `bot/tsconfig.json`
- Create: `bot/.env.example`

- [ ] **Step 1: Initialize bot project**

```bash
mkdir -p /home/noizydev/Sentinel-Bot/bot/src/{api,events,utils}
cd /home/noizydev/Sentinel-Bot/bot
npm init -y
npm install discord.js axios dotenv
npm install -D typescript ts-node @types/node
npx tsc --init
```

- [ ] **Step 2: Configure package.json scripts**

```json
{
  "name": "sentinel-bot",
  "version": "1.0.0",
  "scripts": {
    "start": "ts-node src/index.ts",
    "dev": "ts-node --watch src/index.ts"
  },
  "dependencies": {
    "axios": "^1.6.0",
    "discord.js": "^14.14.0",
    "dotenv": "^16.3.0"
  },
  "devDependencies": {
    "@types/node": "^20.0.0",
    "ts-node": "^10.9.0",
    "typescript": "^5.3.0"
  }
}
```

- [ ] **Step 3: Configure tsconfig.json**

```json
{
  "compilerOptions": {
    "target": "ES2020",
    "module": "commonjs",
    "lib": ["ES2020"],
    "outDir": "./dist",
    "rootDir": "./src",
    "strict": true,
    "esModuleInterop": true,
    "skipLibCheck": true,
    "resolveJsonModule": true
  },
  "include": ["src/**/*"],
  "exclude": ["node_modules"]
}
```

- [ ] **Step 4: Create .env.example**

```bash
# bot/.env.example
DISCORD_BOT_TOKEN=your-discord-bot-token
BACKEND_URL=http://localhost:8080
BOT_API_KEY=sentinel-bot-internal-key
```

- [ ] **Step 5: Commit**

```bash
cd /home/noizydev/Sentinel-Bot
git add bot/
git commit -m "feat: initialize Discord.js bot project"
```

---

## Task 2: Backend API Client

**Files:**
- Create: `bot/src/api/backendClient.ts`

- [ ] **Step 1: Create backend API client**

```typescript
// bot/src/api/backendClient.ts
import axios from 'axios'

const BACKEND_URL = process.env.BACKEND_URL || 'http://localhost:8080'
const BOT_API_KEY = process.env.BOT_API_KEY || ''

const client = axios.create({
  baseURL: BACKEND_URL,
  headers: {
    'X-Bot-Api-Key': BOT_API_KEY,
    'Content-Type': 'application/json',
  },
  timeout: 5000,
})

export interface FilterResult {
  isViolation: boolean
  severity: number
  reason: string | null
}

export interface ViolationReport {
  userId: string
  reason: string
  severity: number
}

export const backendClient = {
  async evaluateMessage(
    guildId: string,
    userId: string,
    content: string
  ): Promise<FilterResult> {
    const res = await client.get('/bot/filter/evaluate', {
      params: { guildId, userId, content },
    })
    return res.data.data as FilterResult
  },

  async isSubscriptionActive(guildId: string): Promise<boolean> {
    const res = await client.get(`/bot/subscription/${guildId}`)
    return res.data.data.active as boolean
  },

  async reportViolation(guildId: string, report: ViolationReport): Promise<void> {
    await client.post(`/bot/violation/${guildId}`, report)
  },
}
```

- [ ] **Step 2: Create logger utility**

```typescript
// bot/src/utils/logger.ts
export const logger = {
  info: (msg: string) => console.log(`[INFO] ${new Date().toISOString()} ${msg}`),
  warn: (msg: string) => console.warn(`[WARN] ${new Date().toISOString()} ${msg}`),
  error: (msg: string, err?: unknown) => console.error(`[ERROR] ${new Date().toISOString()} ${msg}`, err ?? ''),
}
```

- [ ] **Step 3: Commit**

```bash
git add bot/src/
git commit -m "feat: add backend API client and logger for Discord bot"
```

---

## Task 3: Discord Event Handlers

**Files:**
- Create: `bot/src/events/ready.ts`
- Create: `bot/src/events/messageCreate.ts`
- Create: `bot/src/events/guildMemberAdd.ts`

- [ ] **Step 1: Create ready event**

```typescript
// bot/src/events/ready.ts
import { Client } from 'discord.js'
import { logger } from '../utils/logger'

export function registerReadyEvent(client: Client): void {
  client.once('ready', () => {
    logger.info(`Bot logged in as ${client.user?.tag}`)
    client.user?.setActivity('Protecting servers', { type: 3 })
  })
}
```

- [ ] **Step 2: Create messageCreate handler (main moderation)**

```typescript
// bot/src/events/messageCreate.ts
import { Client, Message, GuildMember } from 'discord.js'
import { backendClient } from '../api/backendClient'
import { logger } from '../utils/logger'

export function registerMessageCreateEvent(client: Client): void {
  client.on('messageCreate', async (message: Message) => {
    if (message.author.bot) return
    if (!message.guild) return

    const guildId = message.guild.id
    const userId = message.author.id
    const content = message.content

    try {
      // Check subscription first — only moderate if active
      const isActive = await backendClient.isSubscriptionActive(guildId)
      if (!isActive) return

      // Delegate filtering decision to backend
      const result = await backendClient.evaluateMessage(guildId, userId, content)
      if (!result.isViolation) return

      // Report violation to backend
      await backendClient.reportViolation(guildId, {
        userId,
        reason: result.reason ?? 'Policy violation',
        severity: result.severity,
      })

      // Execute action on Discord based on severity from backend
      await executeAction(message, result.severity, result.reason ?? 'Policy violation')
    } catch (err) {
      logger.error(`Error processing message in guild ${guildId}:`, err)
    }
  })
}

async function executeAction(message: Message, severity: number, reason: string): Promise<void> {
  const member = message.member as GuildMember
  if (!member) return

  try {
    await message.delete()
  } catch {
    // Message may already be deleted
  }

  switch (severity) {
    case 1: // Minor → timeout 10 minutes
      await member.timeout(10 * 60 * 1000, reason)
      logger.info(`Timed out ${member.user.tag} in ${message.guild?.name}: ${reason}`)
      break
    case 2: // Medium → kick
      await member.kick(reason)
      logger.info(`Kicked ${member.user.tag} from ${message.guild?.name}: ${reason}`)
      break
    case 3: // Major → ban
      await message.guild?.bans.create(member.user, { reason })
      logger.info(`Banned ${member.user.tag} from ${message.guild?.name}: ${reason}`)
      break
  }
}
```

- [ ] **Step 3: Create guildMemberAdd handler**

```typescript
// bot/src/events/guildMemberAdd.ts
import { Client, GuildMember } from 'discord.js'
import { backendClient } from '../api/backendClient'
import { logger } from '../utils/logger'

export function registerGuildMemberAddEvent(client: Client): void {
  client.on('guildMemberAdd', async (member: GuildMember) => {
    const guildId = member.guild.id
    try {
      const isActive = await backendClient.isSubscriptionActive(guildId)
      if (!isActive) return
      logger.info(`New member ${member.user.tag} joined ${member.guild.name} (subscription active)`)
    } catch (err) {
      logger.error(`Error on guildMemberAdd:`, err)
    }
  })
}
```

- [ ] **Step 4: Commit**

```bash
git add bot/src/events/
git commit -m "feat: add Discord event handlers (ready, messageCreate, guildMemberAdd)"
```

---

## Task 4: Bot Entry Point

**Files:**
- Create: `bot/src/index.ts`

- [ ] **Step 1: Create main bot entry**

```typescript
// bot/src/index.ts
import 'dotenv/config'
import { Client, GatewayIntentBits } from 'discord.js'
import { registerReadyEvent } from './events/ready'
import { registerMessageCreateEvent } from './events/messageCreate'
import { registerGuildMemberAddEvent } from './events/guildMemberAdd'
import { logger } from './utils/logger'

const client = new Client({
  intents: [
    GatewayIntentBits.Guilds,
    GatewayIntentBits.GuildMessages,
    GatewayIntentBits.MessageContent,
    GatewayIntentBits.GuildMembers,
  ],
})

registerReadyEvent(client)
registerMessageCreateEvent(client)
registerGuildMemberAddEvent(client)

const token = process.env.DISCORD_BOT_TOKEN
if (!token) {
  logger.error('DISCORD_BOT_TOKEN is not set')
  process.exit(1)
}

client.login(token)
  .then(() => logger.info('Bot login initiated'))
  .catch((err) => {
    logger.error('Failed to login:', err)
    process.exit(1)
  })
```

- [ ] **Step 2: TypeScript compile check**

```bash
cd bot
npx tsc --noEmit
```

Expected: No errors

- [ ] **Step 3: Commit**

```bash
cd /home/noizydev/Sentinel-Bot
git add bot/src/index.ts
git commit -m "feat: add bot entry point, wire all Discord event handlers"
```
