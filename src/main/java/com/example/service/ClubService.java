package com.example.service;

import com.example.dto.MemberDto;
import com.example.model.MemberModel;
import com.example.model.PassportModel;
import com.example.repository.MemberRepository;
import com.example.repository.PassportRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor

public class ClubService {
    private final MemberRepository memberRepository;
    private final PassportRepository passportRepository;

    public List<MemberDto> getAllMembers() {
        return memberRepository.findAll().stream()
                .map(member -> new MemberDto(member.getLastName(),
                        member.getFirstName(), member.getMiddleName())).toList();
    }

    public MemberDto getMemberById(Long id) {
        MemberModel member = memberRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Участник не найден"));
        return new MemberDto(member.getLastName(), member.getFirstName(), member.getMiddleName());
    }

    public MemberDto checkIn(UUID secretCode) {
        Optional<PassportModel> passportOptional = passportRepository.findBySecretCode(secretCode);
        if (passportOptional.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Доступ запрещен, код недействителен!");
        }
        PassportModel passportModel = passportOptional.get();
        MemberModel memberModel = passportModel.getMemberModel();
        passportModel.setSecretCode(UUID.randomUUID());
        passportRepository.save(passportModel);
        return new MemberDto(memberModel.getLastName(), memberModel.getFirstName(), memberModel.getMiddleName());
    }

    public UUID createMember(MemberDto dto) {
        MemberModel member = new MemberModel();
        member.setLastName(dto.lastName());
        member.setFirstName(dto.firstName());
        member.setMiddleName(dto.middleName());
        MemberModel savedMember = memberRepository.save(member);
        PassportModel passport = new PassportModel();
        passport.setSecretCode(UUID.randomUUID());
        passport.setMemberModel(savedMember);
        passportRepository.save(passport);
        return passport.getSecretCode();
    }

    public void updateMember(Long id, MemberDto dto) {
        MemberModel member = memberRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Участник не найден"));
        member.setLastName(dto.lastName());
        member.setFirstName(dto.firstName());
        member.setMiddleName(dto.middleName());
        memberRepository.save(member);
    }

    @Transactional
    public void deleteMember(Long id) {
        passportRepository.deleteByMemberModelId(id);
        memberRepository.deleteById(id);
    }

    public UUID updateCode(Long memberId) {
        MemberModel member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Участник не найден"));
        PassportModel passport = new PassportModel();
        passport.setSecretCode(UUID.randomUUID());
        passport.setMemberModel(member);
        passportRepository.save(passport);
        return passport.getSecretCode();
    }

    @Transactional
    public void deleteCode(UUID secretCode) {
        PassportModel passport = passportRepository.findBySecretCode(secretCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Такой код не найден"));
        passportRepository.delete(passport);
    }
}
