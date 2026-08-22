package com.example.dto.mapper;

import com.example.dto.MemberDto;
import com.example.model.MemberModel;

public final class MemberMapper {
    private MemberMapper() {}

    public static MemberDto toDto(MemberModel member) {
        if (member == null) {
            return null;
        }
        return new MemberDto(
                member.getLastName(),
                member.getFirstName(),
                member.getMiddleName()
        );
    }
}
