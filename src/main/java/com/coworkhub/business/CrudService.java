package com.coworkhub.business;

import java.util.List;

public interface CrudService<Q, S> {
    List<S> list(Long locationId);
    S find(Long id);
    S create(Q request);
    S update(Long id, Q request);
    void delete(Long id);
}
