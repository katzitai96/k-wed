package com.kwed.message;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class PlannedMessageRepositoryImpl {
    @PersistenceContext
    private EntityManager entityManager;

    @SuppressWarnings("unchecked")
    public List<PlannedMessage> findAll(Long eventId) {
        String schemaName = "event_" + eventId;
        Query query = entityManager.createNativeQuery(
                "SELECT * FROM \"" + schemaName + "\".planned_messages", PlannedMessage.class);
        return (List<PlannedMessage>) query.getResultList();
    }

    @SuppressWarnings("unchecked")
    public Optional<PlannedMessage> findById(Long id, Long eventId) {
        String schemaName = "event_" + eventId;
        Query query = entityManager.createNativeQuery(
                "SELECT * FROM \"" + schemaName + "\".planned_messages WHERE id = :id", PlannedMessage.class)
                .setParameter("id", id);
        List<PlannedMessage> results = (List<PlannedMessage>) query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @SuppressWarnings("unchecked")
    public List<PlannedMessage> findDueMessages(Long eventId, LocalDateTime currentTime) {
        String schemaName = "event_" + eventId;
        Query query = entityManager.createNativeQuery(
                "SELECT * FROM \"" + schemaName + "\".planned_messages WHERE planned_time <= :currentTime AND sent = false", 
                PlannedMessage.class)
                .setParameter("currentTime", currentTime);
        return (List<PlannedMessage>) query.getResultList();
    }

    @Transactional
    public PlannedMessage save(PlannedMessage plannedMessage, Long eventId) {
        String schemaName = "event_" + eventId;
        
        if (plannedMessage.getId() == null) {
            String sql = "INSERT INTO \"" + schemaName + "\".planned_messages (guest_id, status_to_send_to, planned_time, message_id, sent, created_at) " +
                        "VALUES (:guestId, :statusToSendTo, :plannedTime, :messageId, :sent, :createdAt)";
            entityManager.createNativeQuery(sql)
                .setParameter("guestId", plannedMessage.getGuestId())
                .setParameter("statusToSendTo", plannedMessage.getStatusToSendTo())
                .setParameter("plannedTime", plannedMessage.getPlannedTime())
                .setParameter("messageId", plannedMessage.getMessageId())
                .setParameter("sent", plannedMessage.getSent() != null ? plannedMessage.getSent() : false)
                .setParameter("createdAt", java.time.LocalDateTime.now())
                .executeUpdate();
            entityManager.flush();
            return plannedMessage;
        } else {
            String sql = "UPDATE \"" + schemaName + "\".planned_messages SET guest_id = :guestId, status_to_send_to = :statusToSendTo, " +
                        "planned_time = :plannedTime, message_id = :messageId, sent = :sent WHERE id = :id";
            entityManager.createNativeQuery(sql)
                .setParameter("guestId", plannedMessage.getGuestId())
                .setParameter("statusToSendTo", plannedMessage.getStatusToSendTo())
                .setParameter("plannedTime", plannedMessage.getPlannedTime())
                .setParameter("messageId", plannedMessage.getMessageId())
                .setParameter("sent", plannedMessage.getSent())
                .setParameter("id", plannedMessage.getId())
                .executeUpdate();
            entityManager.flush();
            return plannedMessage;
        }
    }

    @Transactional
    public void delete(PlannedMessage plannedMessage, Long eventId) {
        String schemaName = "event_" + eventId;
        String sql = "DELETE FROM \"" + schemaName + "\".planned_messages WHERE id = :id";
        entityManager.createNativeQuery(sql)
            .setParameter("id", plannedMessage.getId())
            .executeUpdate();
    }
}

