package com.gym.backend.repository;

import com.gym.backend.domain.MemberCoach;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberCoachRepository extends JpaRepository<MemberCoach, Long> {
    Page<MemberCoach> findByCoach_IdAndStatus(Long coachId, String status, Pageable pageable);
    List<MemberCoach> findByMember_IdAndStatus(Long memberId, String status);
    boolean existsByMember_IdAndCoach_IdAndStatus(Long memberId, Long coachId, String status);
}
