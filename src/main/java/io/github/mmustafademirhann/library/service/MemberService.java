package io.github.mmustafademirhann.library.service;

import io.github.mmustafademirhann.library.dto.MemberRequest;
import io.github.mmustafademirhann.library.dto.MemberResponse;
import io.github.mmustafademirhann.library.exception
    .DuplicateResourceException;
import io.github.mmustafademirhann.library.exception
    .NotFoundException;
import io.github.mmustafademirhann.library.model.Member;
import io.github.mmustafademirhann.library.repository
    .MemberRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    @Transactional(readOnly = true)
    public List<MemberResponse> list() {
        return memberRepository.findAll().stream()
            .map(MemberResponse::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public MemberResponse get(Long id) {
        return MemberResponse.from(findById(id));
    }

    @Transactional
    public MemberResponse create(MemberRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException(
                "Email already registered: " + request.email());
        }
        Member member = Member.builder()
            .name(request.name())
            .email(request.email())
            .build();
        return MemberResponse.from(memberRepository.save(member));
    }

    @Transactional
    public void delete(Long id) {
        memberRepository.delete(findById(id));
    }

    Member findById(Long id) {
        return memberRepository.findById(id)
            .orElseThrow(() -> new NotFoundException(
                "Member not found: " + id));
    }
}
