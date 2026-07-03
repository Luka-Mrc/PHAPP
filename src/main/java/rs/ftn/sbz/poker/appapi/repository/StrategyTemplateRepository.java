package rs.ftn.sbz.poker.appapi.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import rs.ftn.sbz.poker.appapi.model.StrategyTemplateEntity;

public interface StrategyTemplateRepository extends JpaRepository<StrategyTemplateEntity, String> {
    List<StrategyTemplateEntity> findAllByOrderByPriorityAscCreatedAtAsc();

    List<StrategyTemplateEntity> findByEnabledTrueOrderByPriorityAscCreatedAtAsc();
}
