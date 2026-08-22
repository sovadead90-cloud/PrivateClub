package com.example;

import com.example.dto.MemberDto;
import com.example.model.MemberModel;
import com.example.model.PassportModel;
import com.example.repository.MemberRepository;
import com.example.repository.PassportRepository;
import com.example.service.ClubService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClubServiceTest {
    @Mock
    private MemberRepository memberRepository;
    @Mock
    private PassportRepository passportRepository;
    @InjectMocks
    private ClubService clubService;

    @Test
    public void getAllMembers_Success() {
        MemberModel member1 = new MemberModel();
        member1.setLastName("Подопытный1");
        member1.setFirstName("Иван");
        member1.setMiddleName("Сергеевич");

        MemberModel member2 = new MemberModel();
        member2.setLastName("Подопытный2");
        member2.setFirstName("Пётр");
        member2.setMiddleName("Алексеевич");
        when(memberRepository.findAll()).thenReturn(List.of(member1, member2));
        List<MemberDto> result = clubService.getAllMembers();
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Подопытный1", result.get(0).lastName());
        assertEquals("Иван", result.get(0).firstName());
        assertEquals("Сергеевич", result.get(0).middleName());
        assertEquals("Подопытный2", result.get(1).lastName());
        assertEquals("Пётр", result.get(1).firstName());
        assertEquals("Алексеевич", result.get(1).middleName());
    }

    @Test
    public void getMemberById_Success() {
        Long targetId = 1L;
        MemberModel testMember = new MemberModel();
        testMember.setId(targetId);
        testMember.setLastName("Подопытный");
        testMember.setFirstName("Алексей");
        testMember.setMiddleName("Иванович");
        when(memberRepository.findById(targetId)).thenReturn(Optional.of(testMember));
        MemberDto result = clubService.getMemberById(targetId);
        assertNotNull(result);
        assertEquals("Подопытный", result.lastName());
        assertEquals("Алексей", result.firstName());
        assertEquals("Иванович", result.middleName());
    }

    @Test
    public void getMemberById_NotFound() {
        Long ghostId = 404L;
        when(memberRepository.findById(ghostId)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () ->
                clubService.getMemberById(ghostId));
    }

    @Test
    public void checkIn_Success() {
        UUID validCode = UUID.randomUUID();
        MemberModel testMember = new MemberModel();
        testMember.setLastName("Подопытный");
        testMember.setFirstName("Руслан");
        testMember.setMiddleName("Алексеевич");

        PassportModel testPassport = new PassportModel();
        testPassport.setSecretCode(validCode);
        testPassport.setMemberModel(testMember);
        when(passportRepository.findBySecretCode(validCode)).thenReturn(Optional.of(testPassport));

        MemberDto result = clubService.checkIn(validCode);

        assertNotNull(result);
        assertEquals("Подопытный", result.lastName());
        assertEquals("Руслан", result.firstName());
        assertEquals("Алексеевич", result.middleName());
        verify(passportRepository, times(1)).save(testPassport);
    }

    @Test
    public void checkIn_WrongCode() {
        UUID fakeCode = UUID.randomUUID();

        when(passportRepository.findBySecretCode(fakeCode)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () ->
                clubService.checkIn(fakeCode));
        verify(passportRepository, never()).save(any());
    }

    @Test
    public void createMember_Success() {
        MemberDto dto = new MemberDto("Подопытный2", "Сергей", "Петрович");
        MemberModel savedMember = new MemberModel();
        savedMember.setId(1L);
        savedMember.setLastName("Подопытный2");
        savedMember.setFirstName("Сергей");
        savedMember.setMiddleName("Петрович");
        when(memberRepository.save(any(MemberModel.class))).thenReturn(savedMember);

        UUID generatedCode = clubService.createMember(dto);
        assertNotNull(generatedCode);
        verify(memberRepository, times(1)).save(any(MemberModel.class));
        verify(passportRepository, times(1)).save(any(PassportModel.class));
    }

    @Test
    public void updateMember_NotFound() {
        Long wrongId = 999L;
        MemberDto updateDto = new MemberDto("Не_тот_Подопытный", "Сергей", "Петрович");
        when(memberRepository.findById(wrongId)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () ->
                clubService.updateMember(wrongId, updateDto));
        verify(memberRepository, never()).save(any());
    }

    @Test
    public void updateCode_Success() {
        Long memberId = 1L;
        MemberModel testMember = new MemberModel();
        testMember.setId(memberId);
        testMember.setLastName("Подопытный2");
        when(memberRepository.findById(memberId)).thenReturn(Optional.of(testMember));
        UUID newCode = clubService.updateCode(memberId);
        assertNotNull(newCode);
        verify(passportRepository, times(1)).save(any(PassportModel.class));
    }

    @Test
    public void updateCode_MemberNotFound() {
        Long ghostId = 404L;
        when(memberRepository.findById(ghostId)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () ->
                clubService.updateCode(ghostId));
        verify(passportRepository, never()).save(any());
    }

    @Test
    public void deleteMember_Success() {
        Long memberId = 1L;

        clubService.deleteMember(memberId);
        verify(passportRepository, times(1)).deleteByMemberModelId(memberId);
        verify(memberRepository, times(1)).deleteById(memberId);
    }

    @Test
    public void deleteCode_Success() {
        UUID codeToDelete = UUID.randomUUID();
        PassportModel testPassport = new PassportModel();
        testPassport.setSecretCode(codeToDelete);
        when(passportRepository.findBySecretCode(codeToDelete)).thenReturn(Optional.of(testPassport));
        clubService.deleteCode(codeToDelete);
        verify(passportRepository, times(1)).delete(testPassport);
    }
}
