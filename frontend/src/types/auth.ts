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
