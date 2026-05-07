import axios from 'axios'

const BACKEND_URL = process.env.BACKEND_URL ?? 'http://localhost:8080'
const BOT_API_KEY = process.env.BOT_API_KEY ?? ''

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
  async evaluateMessage(guildId: string, userId: string, content: string): Promise<FilterResult> {
    const res = await client.get('/bot/filter/evaluate', {
      params: { guildId, userId, content },
    })
    return (res.data as { data: FilterResult }).data
  },

  async isSubscriptionActive(guildId: string): Promise<boolean> {
    const res = await client.get(`/bot/subscription/${guildId}`)
    return (res.data as { data: { active: boolean } }).data.active
  },

  async reportViolation(guildId: string, report: ViolationReport): Promise<void> {
    await client.post(`/bot/violation/${guildId}`, report)
  },
}
