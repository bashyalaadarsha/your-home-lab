# Failover and Recovery

- `CoordinatorFailoverManager.evaluateAndPerformFailover()` checks whether the current coordinator has been seen within `45s`.
- If unreachable, it promotes the designated `BACKUP_COORDINATOR` (or the longest-standing `ONLINE` member), updates `network_identity` and `device_nodes`, and logs a `COORDINATOR_FAILOVER` security event.
- **Offline Messaging**: Messages sent while a recipient is offline are stored as `QUEUED_OFFLINE` and flushed by `MessagingEngine.flushOfflineQueue()` when the peer reconnects.
