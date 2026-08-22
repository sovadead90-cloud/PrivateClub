package com.example.controller;

import com.example.config.WebMappingConfig;
import com.example.dto.MemberDto;
import com.example.dto.PassportDto;
import com.example.service.ClubService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(WebMappingConfig.CLUB_BASE)
@RequiredArgsConstructor
public class ClubController {
    private final ClubService clubService;

    @GetMapping(WebMappingConfig.MEMBER_BY_ID)
    public MemberDto getMemberById(@PathVariable Long id) {
        return clubService.getMemberById(id);
    }

    @PostMapping(WebMappingConfig.CHECK_IN)
    public MemberDto checkIn(@RequestParam UUID secretCode) {
        return clubService.checkIn(secretCode);
    }

    @PostMapping(WebMappingConfig.MEMBERS)
    public PassportDto createMember(@RequestBody MemberDto dto) {
        return clubService.createMember(dto);
    }

    @PutMapping(WebMappingConfig.MEMBER_BY_ID)
    public void updateMember(@PathVariable Long id, @RequestBody MemberDto dto) {
        clubService.updateMember(id, dto);
    }

    @DeleteMapping(WebMappingConfig.MEMBER_BY_ID)
    public void deleteMember(@PathVariable Long id) {
        clubService.deleteMember(id);
    }

    @PostMapping(WebMappingConfig.CODES)
    public PassportDto updateCode(@RequestParam Long memberId) {
        return clubService.createCode(memberId);
    }

    @DeleteMapping(WebMappingConfig.CODES)
    public void deleteCode(@RequestParam UUID secretCode) {
        clubService.deleteCode(secretCode);
    }
}
