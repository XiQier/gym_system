package com.gym.backend.repository;

import com.gym.backend.domain.Measurement;
import com.gym.backend.domain.Member;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MeasurementRepository extends JpaRepository<Measurement, Long> {
    @Query("""
            select m
            from Measurement m
            where (:keyword is null
                or m.member.name like concat('%', :keyword, '%')
                or m.member.phone like concat('%', :keyword, '%'))
              and (:from is null or m.date >= :from)
              and (:to is null or m.date <= :to)
            """)
    Page<Measurement> findAccessiblePageForAdmin(
            @Param("keyword") String keyword,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable);

    @Query("""
            select m
            from Measurement m
            where (m.member.coachId = :coachId
                or exists (
                    select mc.id
                    from MemberCoach mc
                    where mc.member.id = m.member.id
                      and mc.coach.id = :coachId
                      and mc.status = :activeStatus
                ))
              and (:keyword is null
                or m.member.name like concat('%', :keyword, '%')
                or m.member.phone like concat('%', :keyword, '%'))
              and (:from is null or m.date >= :from)
              and (:to is null or m.date <= :to)
            """)
    Page<Measurement> findAccessiblePageForCoach(
            @Param("coachId") Long coachId,
            @Param("activeStatus") String activeStatus,
            @Param("keyword") String keyword,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable);

    @Query("""
            select m
            from Measurement m
            where m.member.userId = :userId
              and (:keyword is null
                or m.member.name like concat('%', :keyword, '%')
                or m.member.phone like concat('%', :keyword, '%'))
              and (:from is null or m.date >= :from)
              and (:to is null or m.date <= :to)
            """)
    Page<Measurement> findAccessiblePageForMember(
            @Param("userId") Long userId,
            @Param("keyword") String keyword,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable);

    Page<Measurement> findByMember_NameContainingOrMember_PhoneContaining(String name, String phone, Pageable pageable);
    Page<Measurement> findByDateBetween(LocalDate from, LocalDate to, Pageable pageable);
    List<Measurement> findByMemberOrderByDateDesc(Member member);
    List<Measurement> findByMember_IdOrderByDateAsc(Long memberId);
    List<Measurement> findByMember_IdAndDateBetweenOrderByDateAsc(Long memberId, LocalDate from, LocalDate to);
    List<Measurement> findByDateBetween(LocalDate from, LocalDate to);
    Optional<Measurement> findTopByMember_IdOrderByDateDescIdDesc(Long memberId);
}
