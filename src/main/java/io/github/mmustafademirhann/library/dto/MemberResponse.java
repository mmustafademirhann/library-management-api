package io.github.mmustafademirhann.library.dto;

import io.github.mmustafademirhann.library.model.Member;
import java.time.LocalDate;

public record MemberResponse(
    Long id,
    String name,
    String email,
    LocalDate memberSince
) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(
            member.getId(),
            member.getName(),
            member.getEmail(),
            member.getMemberSince());
    }
}
