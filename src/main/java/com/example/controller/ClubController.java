package com.example.controller;

import com.example.dto.MemberDto;
import com.example.service.ClubService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/clubs")
@RequiredArgsConstructor
public class ClubController {
    private final ClubService clubService;

    @GetMapping("/members")
    public List<MemberDto> getAllMembers() {
        return clubService.getAllMembers();
    }

    @GetMapping("/members/{id}")
    public MemberDto getMemberById(@PathVariable Long id) {
        return clubService.getMemberById(id);
    }

    @PostMapping("/check-in")
    public MemberDto checkIn(@RequestParam UUID secretCode) {
        return clubService.checkIn(secretCode);
    }

    @PostMapping("/members")
    public UUID createMember(@RequestBody MemberDto dto) {
        return clubService.createMember(dto);
    }

    @PutMapping("/members/{id}")
    public void updateMember(@PathVariable Long id, @RequestBody MemberDto dto) {
        clubService.updateMember(id, dto);
    }

    @DeleteMapping("/members/{id}")
    public void deleteMember(@PathVariable Long id) {
        clubService.deleteMember(id);
    }

    @PostMapping("/codes")
    public UUID updateCode(@RequestParam Long memberId) {
        return clubService.updateCode(memberId);
    }

    @DeleteMapping("/codes")
    public void deleteCode(@RequestParam UUID secretCode) {
        clubService.deleteCode(secretCode);
    }
}
