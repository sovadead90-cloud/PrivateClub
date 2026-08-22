package com.example.repository;

import com.example.model.PassportModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PassportRepository extends JpaRepository<PassportModel, Long> {
    Optional<PassportModel> findBySecretCode(UUID secretCode);
    void deleteByMemberModelId(Long memberId);
}
