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
  logger.error('DISCORD_BOT_TOKEN is not set in .env')
  process.exit(1)
}

client.login(token)
  .then(() => logger.info('Bot login initiated'))
  .catch(err => {
    logger.error('Failed to login:', err)
    process.exit(1)
  })
