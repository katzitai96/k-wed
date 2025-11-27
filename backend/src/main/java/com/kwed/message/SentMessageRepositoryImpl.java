package com.kwed.message;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public class SentMessageRepositoryImpl {
    @PersistenceContext
    private EntityManager entityManager;

    @SuppressWarnings("unchecked")
    public List<SentMessage> findAll(Long eventId) {
        String schemaName = "event_" + eventId;
        Query query = entityManager.createNativeQuery(
                "SELECT * FROM \"" + schemaName + "\".sent_messages", SentMessage.class);
        return (List<SentMessage>) query.getResultList();
    }

    @SuppressWarnings("unchecked")
    public Optional<SentMessage> findById(Long id, Long eventId) {
        String schemaName = "event_" + eventId;
        Query query = entityManager.createNativeQuery(
                "SELECT * FROM \"" + schemaName + "\".sent_messages WHERE id = :id", SentMessage.class)
                .setParameter("id", id);
        List<SentMessage> results = (List<SentMessage>) query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @SuppressWarnings("unchecked")
    public Optional<SentMessage> findByProviderMessageId(String providerMessageId, Long eventId) {
        String schemaName = "event_" + eventId;
        Query query = entityManager.createNativeQuery(
                "SELECT * FROM \"" + schemaName + "\".sent_messages WHERE provider_message_id = :providerMessageId", 
                SentMessage.class)
                .setParameter("providerMessageId", providerMessageId);
        List<SentMessage> results = (List<SentMessage>) query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @SuppressWarnings("unchecked")
    public List<SentMessage> findByGuestId(Long guestId, Long eventId) {
        String schemaName = "event_" + eventId;
        Query query = entityManager.createNativeQuery(
                "SELECT * FROM \"" + schemaName + "\".sent_messages WHERE guest_id = :guestId ORDER BY sent_time DESC", 
                SentMessage.class)
                .setParameter("guestId", guestId);
        return (List<SentMessage>) query.getResultList();
    }

    @Transactional
    public SentMessage save(SentMessage sentMessage, Long eventId) {
        String schemaName = "event_" + eventId;
        
        if (sentMessage.getId() == null) {
            String sql = "INSERT INTO \"" + schemaName + "\".sent_messages (guest_id, content, provider_message_id, status, sent_time) " +
                        "VALUES (:guestId, :content, :providerMessageId, :status, :sentTime)";
            entityManager.createNativeQuery(sql)
                .setParameter("guestId", sentMessage.getGuestId())
                .setParameter("content", sentMessage.getContent())
                .setParameter("providerMessageId", sentMessage.getProviderMessageId())
                .setParameter("status", sentMessage.getStatus())
                .setParameter("sentTime", sentMessage.getSentTime() != null ? sentMessage.getSentTime() : java.time.LocalDateTime.now())
                .executeUpdate();
            entityManager.flush();
            
            // Retrieve the saved sentMessage to get the generated ID
            if (sentMessage.getProviderMessageId() != null) {
                return findByProviderMessageId(sentMessage.getProviderMessageId(), eventId).orElse(sentMessage);
            }
            return sentMessage;
        } else {
            String sql = "UPDATE \"" + schemaName + "\".sent_messages SET guest_id = :guestId, content = :content, " +
                        "provider_message_id = :providerMessageId, status = :status, sent_time = :sentTime WHERE id = :id";
            entityManager.createNativeQuery(sql)
                .setParameter("guestId", sentMessage.getGuestId())
                .setParameter("content", sentMessage.getContent())
                .setParameter("providerMessageId", sentMessage.getProviderMessageId())
                .setParameter("status", sentMessage.getStatus())
                .setParameter("sentTime", sentMessage.getSentTime())
                .setParameter("id", sentMessage.getId())
                .executeUpdate();
            entityManager.flush();
            return sentMessage;
        }
    }
}

