package io.github.mmustafademirhann.library.repository;

import io.github.mmustafademirhann.library.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository
    extends JpaRepository<Member, Long> {

    boolean existsByEmail(String email);
}
