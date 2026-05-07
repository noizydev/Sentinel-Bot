import { Client, ActivityType } from 'discord.js'
import { logger } from '../utils/logger'

export function registerReadyEvent(client: Client): void {
  client.once('ready', () => {
    logger.info(`Bot logged in as ${client.user?.tag}`)
    client.user?.setActivity('Protecting servers', { type: ActivityType.Watching })
  })
}
