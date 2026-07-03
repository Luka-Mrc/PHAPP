package rs.ftn.sbz.poker.appapi.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import rs.ftn.sbz.poker.appapi.model.AppRunEntity;
import rs.ftn.sbz.poker.appapi.model.AppRunType;

public interface AppRunRepository extends JpaRepository<AppRunEntity, String> {
    List<AppRunEntity> findAllBySessionIdOrderByCreatedAtDesc(String sessionId);

    List<AppRunEntity> findAllBySessionIdOrderByCreatedAtDesc(String sessionId, Pageable pageable);

    List<AppRunEntity> findAllByRunTypeOrderByCreatedAtDesc(AppRunType runType, Pageable pageable);

    List<AppRunEntity> findAllBySessionIdAndRunTypeOrderByCreatedAtDesc(String sessionId, AppRunType runType, Pageable pageable);

    List<AppRunEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<AppRunEntity> findAllByOrderByCreatedAtDesc();
}
