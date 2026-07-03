package rs.ftn.sbz.poker.appapi.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rs.ftn.sbz.poker.appapi.dto.SessionRequest;
import rs.ftn.sbz.poker.appapi.dto.SessionResponse;
import rs.ftn.sbz.poker.appapi.model.PokerSessionEntity;
import rs.ftn.sbz.poker.appapi.repository.PokerSessionRepository;

@Service
public class SessionService {

    private final PokerSessionRepository repository;

    public SessionService(PokerSessionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<SessionResponse> list() {
        return repository.findAllByOrderByUpdatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public SessionResponse create(SessionRequest request) {
        if (request == null || isBlank(request.name)) {
            throw new IllegalArgumentException("name je obavezan");
        }
        PokerSessionEntity entity = new PokerSessionEntity(request.name.trim(), request.description);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public SessionResponse update(String id, SessionRequest request) {
        PokerSessionEntity entity = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("sesija nije pronadjena: " + id));
        if (request == null) {
            throw new IllegalArgumentException("session payload je obavezan");
        }
        if (request.name != null) {
            if (request.name.isBlank()) {
                throw new IllegalArgumentException("name ne sme biti prazan");
            }
            entity.setName(request.name.trim());
        }
        if (request.description != null) {
            entity.setDescription(request.description);
        }
        return toResponse(repository.save(entity));
    }

    @Transactional
    public void delete(String id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("sesija nije pronadjena: " + id);
        }
        repository.deleteById(id);
    }

    private SessionResponse toResponse(PokerSessionEntity entity) {
        SessionResponse response = new SessionResponse();
        response.id = entity.getId();
        response.name = entity.getName();
        response.description = entity.getDescription();
        response.createdAt = entity.getCreatedAt();
        response.updatedAt = entity.getUpdatedAt();
        return response;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
