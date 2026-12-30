package np.com.aadarshabashyal.yourhomelab.core.messaging

import np.com.aadarshabashyal.yourhomelab.core.database.dao.DeviceNodeDao
import np.com.aadarshabashyal.yourhomelab.core.database.dao.MessagingDao
import np.com.aadarshabashyal.yourhomelab.core.database.entity.ConversationEntity
import np.com.aadarshabashyal.yourhomelab.core.database.entity.MessageEntity
import np.com.aadarshabashyal.yourhomelab.core.model.MessageDeliveryStatus
import np.com.aadarshabashyal.yourhomelab.core.model.NodeStatus
import np.com.aadarshabashyal.yourhomelab.core.security.CryptoManager
import java.util.Base64
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessagingEngine @Inject constructor(
    private val messagingDao: MessagingDao,
    private val deviceNodeDao: DeviceNodeDao,
    private val cryptoManager: CryptoManager
) {
    suspend fun sendMessage(
        conversationId: String,
        senderNodeId: String,
        recipientNodeId: String?,
        plaintext: String
    ): MessageEntity {
        val now = System.currentTimeMillis()
        val messageKey = cryptoManager.generateAes256Key()
        val encrypted = cryptoManager.encryptAesGcm(plaintext.toByteArray(Charsets.UTF_8), messageKey)

        val recipientOnline = if (recipientNodeId != null) {
            deviceNodeDao.getNode(recipientNodeId)?.status == NodeStatus.ONLINE.name
        } else {
            deviceNodeDao.getAllNodesOnce().any { it.status == NodeStatus.ONLINE.name && !it.isLocalDevice }
        }

        val status = if (recipientOnline) {
            MessageDeliveryStatus.SENT.name
        } else {
            MessageDeliveryStatus.QUEUED_OFFLINE.name
        }

        val entity = MessageEntity(
            messageId = UUID.randomUUID().toString(),
            conversationId = conversationId,
            senderNodeId = senderNodeId,
            recipientNodeId = recipientNodeId,
            encryptedContentBase64 = Base64.getEncoder().encodeToString(encrypted.ciphertext),
            ivBase64 = Base64.getEncoder().encodeToString(encrypted.iv),
            plainPreviewForLocalUi = plaintext,
            deliveryStatus = status,
            timestamp = now,
            deliveredAt = null,
            acknowledgedAt = null
        )

        messagingDao.upsertMessage(entity)
        messagingDao.upsertConversation(
            ConversationEntity(
                conversationId = conversationId,
                title = if (recipientNodeId == null) "Family Group" else "Direct Chat",
                isGroup = recipientNodeId == null,
                lastMessagePreview = plaintext.take(60),
                lastMessageAt = now,
                unreadCount = 0
            )
        )
        return entity
    }

    suspend fun flushOfflineQueue(): Int {
        val queued = messagingDao.getQueuedOfflineMessages()
        var flushed = 0
        for (msg in queued) {
            val targetId = msg.recipientNodeId
            val recipientOnline = if (targetId != null) {
                deviceNodeDao.getNode(targetId)?.status == NodeStatus.ONLINE.name
            } else {
                true
            }
            if (recipientOnline) {
                messagingDao.updateMessageStatus(
                    messageId = msg.messageId,
                    status = MessageDeliveryStatus.DELIVERED.name,
                    deliveredAt = System.currentTimeMillis(),
                    acknowledgedAt = null
                )
                flushed++
            }
        }
        return flushed
    }
}
