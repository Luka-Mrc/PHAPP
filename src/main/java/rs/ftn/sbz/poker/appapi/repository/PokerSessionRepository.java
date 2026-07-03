package rs.ftn.sbz.poker.appapi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import rs.ftn.sbz.poker.appapi.model.PokerSessionEntity;

public interface PokerSessionRepository extends JpaRepository<PokerSessionEntity, String> {
    List<PokerSessionEntity> findAllByOrderByUpdatedAtDesc();
}
