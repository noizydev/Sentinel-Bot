import { Client, GuildMember } from 'discord.js'
import { backendClient } from '../api/backendClient'
import { logger } from '../utils/logger'

export function registerGuildMemberAddEvent(client: Client): void {
  client.on('guildMemberAdd', async (member: GuildMember) => {
    try {
      const isActive = await backendClient.isSubscriptionActive(member.guild.id)
      if (!isActive) return
      logger.info(`New member ${member.user.tag} joined ${member.guild.name} (subscription active)`)
    } catch (err) {
      logger.error('Error on guildMemberAdd:', err)
    }
  })
}
