package trazzo.back.incidents.infrastructure.adapters.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import trazzo.back.incidents.application.port.out.IncidentRepositoryPort;
import trazzo.back.incidents.domain.model.Incident;
import trazzo.back.incidents.domain.model.IncidentState;
import trazzo.back.incidents.infrastructure.adapters.out.persistence.entity.IncidentEntity;
import trazzo.back.incidents.infrastructure.adapters.out.persistence.entity.IncidentPermissionEntity;
import trazzo.back.incidents.infrastructure.adapters.out.persistence.mapper.IncidentMapper;
import trazzo.back.incidents.infrastructure.adapters.out.persistence.repository.IncidentEvidenceSpringDataRepository;
import trazzo.back.incidents.infrastructure.adapters.out.persistence.repository.IncidentPermissionSpringDataRepository;
import trazzo.back.incidents.infrastructure.adapters.out.persistence.repository.IncidentSpringDataRepository;
import trazzo.back.incidents.infrastructure.adapters.out.persistence.repository.IncidentSpecifications;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class IncidentRepositoryAdapter implements IncidentRepositoryPort {

    private static final String FIELD_CREATED_AT = "createdAt";
    private final IncidentSpringDataRepository incidentRepo;
    private final IncidentEvidenceSpringDataRepository evidenceRepo;
    private final IncidentPermissionSpringDataRepository permissionRepo;

    @Override
    public Incident save(Incident incident) {
        var entity = IncidentMapper.toEntity(incident);
        boolean isNew = entity.getId() == null;
        var saved = incidentRepo.save(entity);
        if (isNew && entity.getPermission() != null) {
            entity.getPermission().setIncidentId(saved.getId());
            permissionRepo.save(entity.getPermission());
        } else if (!isNew && entity.getPermission() != null) {
            var existingPerm = permissionRepo.findByIncidentId(saved.getId()).orElse(null);
            if (existingPerm != null) {
                entity.getPermission().setId(existingPerm.getId());
            }
            entity.getPermission().setIncidentId(saved.getId());
            permissionRepo.save(entity.getPermission());
        }
        return findById(saved.getId()).orElseThrow();
    }

    @Override
    public Optional<Incident> findById(Integer id) {
        if (id == null) return Optional.empty();
        return incidentRepo.findById(id).map(entity -> {
            var permission = permissionRepo.findByIncidentId(id).orElse(null);
            entity.setPermission(permission);
            return IncidentMapper.toDomain(entity);
        });
    }

    @Override
    public List<Incident> findAll(Integer tenantUserId, String state, Integer tipoId,
                                  LocalDateTime desde, LocalDateTime hasta, String search,
                                  int page, int size, String sort) {
        var sortObj = parseSort(sort);
        var pageable = PageRequest.of(page, size, sortObj);
        var incidentState = parseState(state);
        var specification = IncidentSpecifications.byFilters(
                tenantUserId,
                incidentState,
                tipoId,
                desde,
                hasta,
                search
        );
        Page<IncidentEntity> result = incidentRepo.findAll(specification, pageable);

        var permissionByIncidentId = loadPermissions(result);

        result.forEach(entity -> {
            var perm = permissionByIncidentId.get(entity.getId());
            entity.setPermission(perm);
        });

        return result.stream()
                .map(IncidentMapper::toDomain)
                .toList();
    }

    @Override
    public long count(Integer tenantUserId, String state, Integer tipoId,
                      LocalDateTime desde, LocalDateTime hasta, String search) {
        var incidentState = parseState(state);
        var specification = IncidentSpecifications.byFilters(
                tenantUserId,
                incidentState,
                tipoId,
                desde,
                hasta,
                search
        );
        return incidentRepo.count(specification);
    }

    @Override
    public void deleteById(Integer id) {
        if (id == null) return;
        evidenceRepo.deleteByIncidentId(id);
        permissionRepo.deleteByIncidentId(id);
        incidentRepo.deleteById(id);
    }

    private Map<Integer, IncidentPermissionEntity> loadPermissions(Page<IncidentEntity> page) {
        var incidentIds = page.stream()
                .map(IncidentEntity::getId)
                .toList();
        return permissionRepo.findByIncidentIdIn(incidentIds)
                .stream()
                .collect(Collectors.toMap(IncidentPermissionEntity::getIncidentId, p -> p));
    }

    private static IncidentState parseState(String state) {
        if (state == null || state.isBlank()) return null;
        try {
            return IncidentState.valueOf(state.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Estado de incidencia invalido: " + state);
        }
    }

    private Sort parseSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return Sort.by(Sort.Direction.DESC, FIELD_CREATED_AT);
        }
        var parts = sort.split(",");
        var field = mapSortField(parts[0].trim());
        var direction = parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim())
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(direction, field);
    }

    private String mapSortField(String field) {
        return switch (field) {
            case "created_at", FIELD_CREATED_AT -> FIELD_CREATED_AT;
            case "updated_at", "updatedAt" -> "updatedAt";
            case "state" -> "state";
            default -> FIELD_CREATED_AT;
        };
    }
}
