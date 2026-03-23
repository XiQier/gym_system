package com.gym.backend.repository;

import com.gym.backend.domain.Member;
import com.gym.backend.domain.MemberStatus;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Page<Member> findByNameContainingOrPhoneContaining(String name, String phone, Pageable pageable);
    Page<Member> findByStatus(MemberStatus status, Pageable pageable);
    Page<Member> findByUserId(Long userId, Pageable pageable);
    Page<Member> findByUserIdAndNameContainingOrUserIdAndPhoneContaining(Long userId, String name, Long userId2, String phone, Pageable pageable);
    Page<Member> findByCoachId(Long coachId, Pageable pageable);
    Page<Member> findByCoachIdAndStatus(Long coachId, MemberStatus status, Pageable pageable);
    Page<Member> findByCoachIdAndNameContainingOrCoachIdAndPhoneContaining(Long coachId, String name, Long coachId2, String phone, Pageable pageable);
    Optional<Member> findById(Long id);
}
