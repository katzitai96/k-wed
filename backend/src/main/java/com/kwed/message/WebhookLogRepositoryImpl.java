package com.kwed.message;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public class WebhookLogRepositoryImpl {
    @PersistenceContext
    private EntityManager entityManager;

    @SuppressWarnings("unchecked")
    public List<WebhookLog> findAll(Long eventId) {
        String schemaName = "event_" + eventId;
        Query query = entityManager.createNativeQuery(
                "SELECT * FROM \"" + schemaName + "\".webhook_logs ORDER BY received_at DESC", WebhookLog.class);
        return (List<WebhookLog>) query.getResultList();
    }

    @SuppressWarnings("unchecked")
    public Optional<WebhookLog> findById(Long id, Long eventId) {
        String schemaName = "event_" + eventId;
        Query query = entityManager.createNativeQuery(
                "SELECT * FROM \"" + schemaName + "\".webhook_logs WHERE id = :id", WebhookLog.class)
                .setParameter("id", id);
        List<WebhookLog> results = (List<WebhookLog>) query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @SuppressWarnings("unchecked")
    public List<WebhookLog> findByMessageId(String messageId, Long eventId) {
        String schemaName = "event_" + eventId;
        Query query = entityManager.createNativeQuery(
                "SELECT * FROM \"" + schemaName + "\".webhook_logs WHERE message_id = :messageId ORDER BY received_at DESC", 
                WebhookLog.class)
                .setParameter("messageId", messageId);
        return (List<WebhookLog>) query.getResultList();
    }

    @Transactional
    public WebhookLog save(WebhookLog webhookLog, Long eventId) {
        String schemaName = "event_" + eventId;
        
        if (webhookLog.getId() == null) {
            String sql = "INSERT INTO \"" + schemaName + "\".webhook_logs (message_id, event, payload, received_at) " +
                        "VALUES (:messageId, :event, CAST(:payload AS JSON), :receivedAt)";
            entityManager.createNativeQuery(sql)
                .setParameter("messageId", webhookLog.getMessageId())
                .setParameter("event", webhookLog.getEvent())
                .setParameter("payload", webhookLog.getPayload())
                .setParameter("receivedAt", webhookLog.getReceivedAt() != null ? webhookLog.getReceivedAt() : java.time.LocalDateTime.now())
                .executeUpdate();
            entityManager.flush();
            
            // Retrieve the saved webhookLog to get the generated ID
            return findByMessageId(webhookLog.getMessageId(), eventId).stream().findFirst().orElse(webhookLog);
        } else {
            String sql = "UPDATE \"" + schemaName + "\".webhook_logs SET message_id = :messageId, event = :event, " +
                        "payload = CAST(:payload AS JSON), received_at = :receivedAt WHERE id = :id";
            entityManager.createNativeQuery(sql)
                .setParameter("messageId", webhookLog.getMessageId())
                .setParameter("event", webhookLog.getEvent())
                .setParameter("payload", webhookLog.getPayload())
                .setParameter("receivedAt", webhookLog.getReceivedAt())
                .setParameter("id", webhookLog.getId())
                .executeUpdate();
            entityManager.flush();
            return webhookLog;
        }
    }
}

