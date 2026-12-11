package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.*;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MemberRepository extends JpaRepository<Member, Long> {
    boolean existsByDocumentNumber(String documentNumber);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    boolean existsByAccountUsername(String username);

    @Query("select m from Member m join fetch m.plan where lower(m.fullName) like :name and (:status is null or m.status = :status)")
    List<Member> search(@Param("name") String name, @Param("status") MemberStatus status);

    boolean existsByPlanId(Long planId);

    java.util.Optional<Member> findByAccountUsername(String username);
}
