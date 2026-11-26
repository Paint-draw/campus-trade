import { useUserStore } from '@/stores/user'
import { Client, Frame, Message } from '@stomp/stompjs'
// @ts-ignore
import SockJS from 'sockjs-client'

type MessageHandler = (body: any) => void

class WebSocketService {
  private client: Client | null = null
  private chatHandlers: Set<MessageHandler> = new Set()
  private notificationHandlers: Set<MessageHandler> = new Set()
  private unreadHandlers: Set<MessageHandler> = new Set()
  private connected = false
  private currentUserId: string | number | null = null

  /** 建立 WebSocket 连接 */
  connect() {
    const userStore = useUserStore()
    if (!userStore.isLogin || !userStore.userInfo) return
    const userId = userStore.userInfo.id
    this.currentUserId = userId
    const token = userStore.token

    if (this.client?.active) return

    this.client = new Client({
      webSocketFactory: () => new SockJS(`/api/message/ws?token=${encodeURIComponent(token)}`),
      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },
      debug: (str: string) => {
        // DEV only logging - disabled in production
      },
      reconnectDelay: 5000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
    })

    this.client.onConnect = (frame: Frame) => {
      this.connected = true
      console.log('[WS] 连接成功')

      // 订阅聊天消息
      this.client!.subscribe(`/user/${userId}/chat`, (msg: Message) => {
        try {
          const body = JSON.parse(msg.body)
          this.chatHandlers.forEach(h => h(body))
        } catch (e) {
          console.error('[WS] 解析聊天消息失败', e)
        }
      })

      // 订阅通知
      this.client!.subscribe(`/user/${userId}/notification`, (msg: Message) => {
        try {
          const body = JSON.parse(msg.body)
          this.notificationHandlers.forEach(h => h(body))
        } catch (e) {
          console.error('[WS] 解析通知失败', e)
        }
      })

      // 订阅未读数更新
      this.client!.subscribe(`/user/${userId}/unread`, (msg: Message) => {
        try {
          const body = JSON.parse(msg.body)
          this.unreadHandlers.forEach(h => h(body))
        } catch (e) {
          console.error('[WS] 解析未读数失败', e)
        }
      })
    }

    this.client.onDisconnect = () => {
      this.connected = false
      console.log('[WS] 断开连接')
    }

    this.client.onStompError = (frame: Frame) => {
      console.error('[WS] STOMP错误', frame.headers['message'])
    }

    this.client.activate()
  }

  /** 断开连接 */
  disconnect() {
    this.client?.deactivate()
    this.connected = false
  }

  /** 注册聊天消息回调 */
  onChatMessage(handler: MessageHandler) {
    this.chatHandlers.add(handler)
    return () => this.chatHandlers.delete(handler)
  }

  /** 注册通知回调 */
  onNotification(handler: MessageHandler) {
    this.notificationHandlers.add(handler)
    return () => this.notificationHandlers.delete(handler)
  }

  /** 注册未读数更新回调 */
  onUnread(handler: MessageHandler) {
    this.unreadHandlers.add(handler)
    return () => this.unreadHandlers.delete(handler)
  }

  /** 是否已连接 */
  isConnected() {
    return this.connected
  }
}

export const wsService = new WebSocketService()
