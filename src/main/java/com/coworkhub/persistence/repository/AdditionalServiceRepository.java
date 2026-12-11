package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdditionalServiceRepository extends JpaRepository<AdditionalService, Long> {

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
