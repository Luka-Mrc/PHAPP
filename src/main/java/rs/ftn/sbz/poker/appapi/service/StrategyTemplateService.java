package rs.ftn.sbz.poker.appapi.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rs.ftn.sbz.poker.api.dto.AdviceRequest;
import rs.ftn.sbz.poker.api.dto.AdviceResponse;
import rs.ftn.sbz.poker.appapi.dto.AppliedTemplateResponse;
import rs.ftn.sbz.poker.appapi.dto.StrategyTemplateRequest;
import rs.ftn.sbz.poker.appapi.dto.StrategyTemplateResponse;
import rs.ftn.sbz.poker.appapi.model.StrategyTemplateEntity;
import rs.ftn.sbz.poker.appapi.model.StrategyTemplateType;
import rs.ftn.sbz.poker.appapi.repository.StrategyTemplateRepository;
import rs.ftn.sbz.poker.model.ActionType;
import rs.ftn.sbz.poker.model.SpotType;
import rs.ftn.sbz.poker.model.TextureType;

@Service
public class StrategyTemplateService {

    private final StrategyTemplateRepository repository;

    public StrategyTemplateService(StrategyTemplateRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<StrategyTemplateResponse> list() {
        return repository.findAllByOrderByPriorityAscCreatedAtAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public StrategyTemplateResponse create(StrategyTemplateRequest request) {
        StrategyTemplateEntity entity = new StrategyTemplateEntity();
        applyRequest(entity, request, true);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public StrategyTemplateResponse update(String id, StrategyTemplateRequest request) {
        StrategyTemplateEntity entity = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("template nije pronadjen: " + id));
        applyRequest(entity, request, false);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(String id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("template nije pronadjen: " + id);
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<AppliedTemplateResponse> applyToAdvice(AdviceRequest request, AdviceResponse response) {
        for (StrategyTemplateEntity template : repository.findByEnabledTrueOrderByPriorityAscCreatedAtAsc()) {
            AppliedTemplateResponse applied = applySingle(template, request, response);
            if (applied != null) {
                return List.of(applied);
            }
        }
        return List.of();
    }

    private AppliedTemplateResponse applySingle(StrategyTemplateEntity template, AdviceRequest request, AdviceResponse response) {
        if (response == null || response.recommendation == null || request == null) {
            return null;
        }
        StrategyTemplateType type = template.getTemplateType();
        boolean valueSpot = response.situation != null && response.situation.getType() == SpotType.STRONG_VALUE_SPOT;
        boolean semiBluff = response.situation != null && response.situation.getType() == SpotType.SEMI_BLUFF_SPOT;
        boolean dryBoard = response.boardTexture != null && response.boardTexture.getType() == TextureType.DRY;

        if (type == StrategyTemplateType.VALUE_RAISE_MULTIPLIER
                && response.recommendation.getAction() == ActionType.RAISE
                && valueSpot) {
            return resize(template, response, request.pot * template.getValue(), "value raise sizing");
        }
        if (type == StrategyTemplateType.DRY_VALUE_BET_FRACTION
                && response.recommendation.getAction() == ActionType.BET
                && valueSpot
                && dryBoard) {
            return resize(template, response, request.pot * template.getValue(), "dry board value bet sizing");
        }
        if (type == StrategyTemplateType.SEMI_BLUFF_RAISE_MULTIPLIER
                && response.recommendation.getAction() == ActionType.RAISE
                && semiBluff) {
            return resize(template, response, request.pot * template.getValue(), "semi-bluff raise sizing");
        }
        return null;
    }

    private AppliedTemplateResponse resize(StrategyTemplateEntity template, AdviceResponse response,
                                           double newSize, String effect) {
        double rounded = Math.round(newSize * 100.0) / 100.0;
        double oldSize = response.recommendation.getSize();
        response.recommendation.setSize(rounded);
        String explanation = response.recommendation.getExplanation();
        String suffix = " Primenjen template '" + template.getName() + "' (" + effect + ").";
        response.recommendation.setExplanation((explanation == null ? "" : explanation) + suffix);
        return new AppliedTemplateResponse(
                template.getId(),
                template.getName(),
                template.getTemplateType(),
                template.getValue(),
                effect + ": " + oldSize + " -> " + rounded);
    }

    private void applyRequest(StrategyTemplateEntity entity, StrategyTemplateRequest request, boolean creating) {
        if (request == null) {
            throw new IllegalArgumentException("template payload je obavezan");
        }
        if (creating || request.name != null) {
            if (isBlank(request.name)) {
                throw new IllegalArgumentException("name je obavezan");
            }
            entity.setName(request.name.trim());
        }
        if (creating || request.type != null) {
            if (request.type == null) {
                throw new IllegalArgumentException("type je obavezan");
            }
            entity.setTemplateType(request.type);
        }
        if (creating || request.value != null) {
            if (request.value == null || request.value <= 0) {
                throw new IllegalArgumentException("value mora biti veci od 0");
            }
            entity.setValue(request.value);
        }
        if (request.enabled != null) {
            entity.setEnabled(request.enabled);
        } else if (creating) {
            entity.setEnabled(true);
        }
        if (request.priority != null) {
            entity.setPriority(request.priority);
        }
        if (request.description != null || creating) {
            entity.setDescription(request.description);
        }
    }

    private StrategyTemplateResponse toResponse(StrategyTemplateEntity entity) {
        StrategyTemplateResponse response = new StrategyTemplateResponse();
        response.id = entity.getId();
        response.name = entity.getName();
        response.type = entity.getTemplateType();
        response.enabled = entity.isEnabled();
        response.value = entity.getValue();
        response.priority = entity.getPriority();
        response.description = entity.getDescription();
        response.createdAt = entity.getCreatedAt();
        response.updatedAt = entity.getUpdatedAt();
        return response;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
