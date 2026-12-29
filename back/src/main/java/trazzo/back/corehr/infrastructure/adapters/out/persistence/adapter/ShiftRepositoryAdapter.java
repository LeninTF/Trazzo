package trazzo.back.corehr.infrastructure.adapters.out.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import trazzo.back.corehr.application.port.out.ShiftRepositoryPort;
import trazzo.back.corehr.domain.model.schedule.Shift;
import trazzo.back.corehr.infrastructure.adapters.out.persistence.mapper.ShiftMapper;
import trazzo.back.corehr.infrastructure.adapters.out.persistence.repository.ShiftJpaRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShiftRepositoryAdapter implements ShiftRepositoryPort {

    private static final String FIELD_CREATED_AT = "createdAt";
    private final ShiftJpaRepository shiftRepo;

    @Override
    @Transactional
    public Shift save(Shift shift) {
        var entity = ShiftMapper.toEntity(shift);
        var saved = shiftRepo.save(entity);
        return ShiftMapper.toDomain(saved);
    }

    @Override
    public Optional<Shift> findById(Long id) {
        return shiftRepo.findById(id).map(ShiftMapper::toDomain);
    }

    @Override
    public List<Shift> findAll(String search, int page, int size, String sort) {
        var sortObj = SortUtils.parseSort(sort, f -> switch (f) {
            case "name" -> "name";
            case "created_at", FIELD_CREATED_AT -> FIELD_CREATED_AT;
            case "updated_at", "updatedAt" -> "updatedAt";
            default -> FIELD_CREATED_AT;
        });
        var pageable = PageRequest.of(page, size, sortObj);
        return (search == null || search.isBlank()
                ? shiftRepo.findAll(pageable)
                : shiftRepo.findByNameContainingIgnoreCase(search, pageable))
                .stream()
                .map(ShiftMapper::toDomain)
                .toList();
    }

    @Override
    public long count(String search) {
        if (search == null || search.isBlank()) {
            return shiftRepo.count();
        }
        return shiftRepo.countByNameContainingIgnoreCase(search);
    }

    @Override
    public boolean existsByName(String name) {
        return shiftRepo.existsByName(name);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        shiftRepo.deleteById(id);
    }

}
