package com.example;

import com.example.controller.ClubController;

import com.example.dto.MemberDto;
import com.example.service.ClubService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClubController.class)
public class ClubControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClubService clubService;

    @Test
    public void getAllMembers_ShouldReturnList() throws Exception {
        List<MemberDto> expectedList = List.of(
                new MemberDto("Петров", "Иван", "Иванович"),
                new MemberDto("Иванов", "Пётр", "Петрович"));
        when(clubService.getAllMembers()).thenReturn(expectedList);
        mockMvc.perform(get("/api/v1/clubs/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].lastName").value("Петров"))
                .andExpect(jsonPath("$[1].lastName").value("Иванов"));
    }

    @Test
    public void getMemberById_ShouldReturnMember() throws Exception {
        Long memberId = 1L;
        MemberDto expectedDto = new MemberDto("Петров", "Иван", "Иванович");
        when(clubService.getMemberById(memberId)).thenReturn(expectedDto);
        mockMvc.perform(get("/api/v1/clubs/members/" + memberId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Петров"));
    }

    @Test
    public void checkIn_ShouldReturnMemberDto() throws Exception {
        UUID testCode = UUID.randomUUID();
        MemberDto expectedDto = new MemberDto("Петров", "Иван", "Иванович");
        when(clubService.checkIn(testCode)).thenReturn(expectedDto);
        mockMvc.perform(post("/api/v1/clubs/check-in")
                        .param("secretCode", testCode.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Петров"));
    }

    @Test
    public void createMember_ShouldReturnGeneratedUuid() throws Exception {
        UUID generateCode = UUID.randomUUID();
        String json = "{\"lastName\":\"Петров\",\"firstName\":\"Иван\",\"middleName\":\"Иванович\"}";
        when(clubService.createMember(any(MemberDto.class))).thenReturn(generateCode);
        mockMvc.perform(post("/api/v1/clubs/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(generateCode.toString()));
    }

    @Test
    public void updateMember_ShouldReturnStatusOk() throws Exception {
        Long memberId = 1L;
        String json = "{\"lastName\":\"Петров\",\"firstName\":\"Иван\",\"middleName\":\"Иванович\"}";
        doNothing().when(clubService).updateMember(eq(memberId), any(MemberDto.class));
        mockMvc.perform(put("/api/v1/clubs/members/" + memberId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    public void deleteMember_ShouldReturnStatusOk() throws Exception {
        Long memberId = 1L;
        doNothing().when(clubService).deleteMember(memberId);
        mockMvc.perform(delete("/api/v1/clubs/members/" + memberId))
                .andExpect(status().isOk());
    }

    @Test
    public void updateCode_ShouldReturnNewUuid() throws Exception {
        Long memberId = 1L;
        UUID newCode = UUID.randomUUID();
        when(clubService.updateCode(memberId)).thenReturn(newCode);
        mockMvc.perform(post("/api/v1/clubs/codes")
                        .param("memberId", memberId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(newCode.toString()));
    }

    @Test
    public void deleteCode_ShouldReturnStatusOk() throws Exception {
        UUID codeToDelete = UUID.randomUUID();
        doNothing().when(clubService).deleteCode(codeToDelete);
        mockMvc.perform(delete("/api/v1/clubs/codes")
                        .param("secretCode", codeToDelete.toString()))
                .andExpect(status().isOk());
    }
}
