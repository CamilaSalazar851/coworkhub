package com.coworkhub.business;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

// Lo comun a los cinco catalogos: cada uno solo define sus diferencias
@Transactional
public abstract class AbstractCrudService<T, Q, S> implements CrudService<Q, S> {

    protected abstract JpaRepository<T, Long> repository();
    protected abstract T newEntity();
    protected abstract void apply(T entity, Q request, Long id);
    protected abstract S toResponse(T entity);
    protected abstract boolean inUse(Long id);

    protected List<T> findAll(Long locationId) {
        return repository().findAll();
    }

    @Override
    public List<S> list(Long locationId) {
        return findAll(locationId).stream().map(this::toResponse).toList();
    }

    @Override
    public S find(Long id) {
        return toResponse(get(id));
    }

    @Override
    public S create(Q request) {
        T entity = newEntity();
        apply(entity, request, 0L);
        return toResponse(repository().save(entity));
    }

    @Override
    public S update(Long id, Q request) {
        T entity = get(id);
        apply(entity, request, id);
        return toResponse(entity);
    }

    @Override
    public void delete(Long id) {
        T entity = get(id);
        if (inUse(id)) {
            throw BusinessException.rule("RN-12", "No se puede eliminar porque esta en uso");
        }
        repository().delete(entity);
    }

    private T get(Long id) {
        return repository().findById(id).orElseThrow(() -> BusinessException.notFound("El recurso"));
    }

    protected void unique(boolean exists) {
        if (exists) {
            throw BusinessException.rule("RN-11", "Ya existe un registro con ese nombre");
        }
    }
}
