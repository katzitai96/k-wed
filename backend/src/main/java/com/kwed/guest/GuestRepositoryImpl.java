package com.kwed.guest;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public class GuestRepositoryImpl {
    @PersistenceContext
    private EntityManager entityManager;

    @SuppressWarnings("unchecked")
    public List<Guest> findAll(Long eventId) {
        String schemaName = "event_" + eventId;
        Query query = entityManager.createNativeQuery(
                "SELECT * FROM \"" + schemaName + "\".guests", Guest.class);
        return (List<Guest>) query.getResultList();
    }

    @SuppressWarnings("unchecked")
    public Optional<Guest> findById(Long id, Long eventId) {
        String schemaName = "event_" + eventId;
        Query query = entityManager.createNativeQuery(
                "SELECT * FROM \"" + schemaName + "\".guests WHERE id = :id", Guest.class)
                .setParameter("id", id);
        List<Guest> results = (List<Guest>) query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @SuppressWarnings("unchecked")
    public Optional<Guest> findByPhone(String phone, Long eventId) {
        String schemaName = "event_" + eventId;
        Query query = entityManager.createNativeQuery(
                "SELECT * FROM \"" + schemaName + "\".guests WHERE phone = :phone", Guest.class)
                .setParameter("phone", phone);
        List<Guest> results = (List<Guest>) query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Transactional
    public Guest save(Guest guest, Long eventId) {
        String schemaName = "event_" + eventId;
        
        if (guest.getId() == null) {
            String sql = "INSERT INTO \"" + schemaName + "\".guests (name, phone, group_name, status, transportation, food, notes, rsvp_token, party_size, created_at) " +
                        "VALUES (:name, :phone, :groupName, :status, :transportation, :food, :notes, :rsvpToken, :partySize, :createdAt)";
            entityManager.createNativeQuery(sql)
                .setParameter("name", guest.getName())
                .setParameter("phone", guest.getPhone())
                .setParameter("groupName", guest.getGroupName())
                .setParameter("status", guest.getStatus())
                .setParameter("transportation", guest.getTransportation())
                .setParameter("food", guest.getFood())
                .setParameter("notes", guest.getNotes())
                .setParameter("rsvpToken", guest.getRsvpToken())
                .setParameter("partySize", guest.getPartySize())
                .setParameter("createdAt", java.time.LocalDateTime.now())
                .executeUpdate();
            entityManager.flush();
            
            // Retrieve the saved guest to get the generated ID
            return findByPhone(guest.getPhone(), eventId).orElse(guest);
        } else {
            String sql = "UPDATE \"" + schemaName + "\".guests SET name = :name, phone = :phone, " +
                        "group_name = :groupName, status = :status, transportation = :transportation, food = :food, " +
                        "notes = :notes, rsvp_token = :rsvpToken, party_size = :partySize, updated_at = :updatedAt " +
                        "WHERE id = :id";
            entityManager.createNativeQuery(sql)
                .setParameter("name", guest.getName())
                .setParameter("phone", guest.getPhone())
                .setParameter("groupName", guest.getGroupName())
                .setParameter("status", guest.getStatus())
                .setParameter("transportation", guest.getTransportation())
                .setParameter("food", guest.getFood())
                .setParameter("notes", guest.getNotes())
                .setParameter("rsvpToken", guest.getRsvpToken())
                .setParameter("partySize", guest.getPartySize())
                .setParameter("updatedAt", java.time.LocalDateTime.now())
                .setParameter("id", guest.getId())
                .executeUpdate();
            entityManager.flush();
            return guest;
        }
    }

    @Transactional
    public void delete(Guest guest, Long eventId) {
        String schemaName = "event_" + eventId;
        String sql = "DELETE FROM \"" + schemaName + "\".guests WHERE id = :id";
        entityManager.createNativeQuery(sql)
            .setParameter("id", guest.getId())
            .executeUpdate();
    }
}

