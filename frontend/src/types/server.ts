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
