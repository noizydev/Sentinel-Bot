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
