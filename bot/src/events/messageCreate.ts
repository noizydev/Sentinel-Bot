import { Client, Message, GuildMember } from 'discord.js'
import { backendClient } from '../api/backendClient'
import { logger } from '../utils/logger'

export function registerMessageCreateEvent(client: Client): void {
  client.on('messageCreate', async (message: Message) => {
    if (message.author.bot || !message.guild) return

    const guildId = message.guild.id
    const userId = message.author.id
    const content = message.content

    try {
      const isActive = await backendClient.isSubscriptionActive(guildId)
      if (!isActive) return

      const result = await backendClient.evaluateMessage(guildId, userId, content)
      if (!result.isViolation) return

      await backendClient.reportViolation(guildId, {
        userId,
        reason: result.reason ?? 'Policy violation',
        severity: result.severity,
      })

      await executeAction(message, result.severity, result.reason ?? 'Policy violation')
    } catch (err) {
      logger.error(`Error processing message in guild ${guildId}:`, err)
    }
  })
}

async function executeAction(message: Message, severity: number, reason: string): Promise<void> {
  const member = message.member as GuildMember | null
  if (!member) return

  try { await message.delete() } catch (_) { /* already deleted */ }

  switch (severity) {
    case 1:
      await member.timeout(10 * 60 * 1000, reason)
      logger.info(`[TIMEOUT] ${member.user.tag} in ${message.guild?.name}: ${reason}`)
      break
    case 2:
      await member.kick(reason)
      logger.info(`[KICK] ${member.user.tag} from ${message.guild?.name}: ${reason}`)
      break
    case 3:
      await message.guild?.bans.create(member.user, { reason })
      logger.info(`[BAN] ${member.user.tag} from ${message.guild?.name}: ${reason}`)
      break
  }
}
