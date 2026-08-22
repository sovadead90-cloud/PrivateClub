package com.example.service;

import com.example.dto.MemberDto;
import com.example.dto.PassportDto;
import com.example.dto.mapper.MemberMapper;
import com.example.exception.InvalidSecretCodeException;
import com.example.exception.MemberNotFoundException;
import com.example.model.MemberModel;
import com.example.model.PassportModel;
import com.example.repository.MemberRepository;
import com.example.repository.PassportRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor

public class ClubService {
    private final MemberRepository memberRepository;
    private final PassportRepository passportRepository;

    public MemberDto getMemberById(Long id) {
        MemberModel member = memberRepository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException("Участник не найден"));
        return MemberMapper.toDto(member);
    }
    public MemberDto checkIn(UUID secretCode) {
        PassportModel passportModel = passportRepository.findBySecretCode(secretCode)
                .orElseThrow(() -> new InvalidSecretCodeException("Доступ запрещен, код недействителен!"));
        MemberModel memberModel = passportModel.getMemberModel();
        passportModel.setSecretCode(UUID.randomUUID());
        passportRepository.save(passportModel);

        return MemberMapper.toDto(memberModel);
    }

    public PassportDto createMember(MemberDto dto) {
        MemberModel member = new MemberModel();
        member.setLastName(dto.lastName());
        member.setFirstName(dto.firstName());
        member.setMiddleName(dto.middleName());
        MemberModel savedMember = memberRepository.save(member);
        PassportModel passport = new PassportModel();
        passport.setSecretCode(UUID.randomUUID());
        passport.setMemberModel(savedMember);
        passportRepository.save(passport);
        return new PassportDto(passport.getSecretCode());
    }

    public void updateMember(Long id, MemberDto dto) {
        MemberModel member = memberRepository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException("Участник не найден"));
        member.setLastName(dto.lastName());
        member.setFirstName(dto.firstName());
        member.setMiddleName(dto.middleName());
        memberRepository.save(member);
    }

    public void deleteMember(Long id) {
        passportRepository.deleteByMemberModelId(id);
        memberRepository.deleteById(id);
    }

    public PassportDto createCode(Long memberId) {
        MemberModel member = memberRepository.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException("Участник не найден"));
        PassportModel passport = new PassportModel();
        passport.setSecretCode(UUID.randomUUID());
        passport.setMemberModel(member);
        passportRepository.save(passport);
        return new PassportDto(passport.getSecretCode());
    }

    public void deleteCode(UUID secretCode) {
        PassportModel passport = passportRepository.findBySecretCode(secretCode)
                .orElseThrow(() -> new InvalidSecretCodeException("Такой код не найден"));
        passportRepository.delete(passport);
    }
}
