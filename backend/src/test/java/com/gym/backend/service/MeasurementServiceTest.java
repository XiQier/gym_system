package com.gym.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gym.backend.domain.Measurement;
import com.gym.backend.domain.Member;
import com.gym.backend.dto.measurement.MeasurementListItem;
import com.gym.backend.repository.MemberCoachRepository;
import com.gym.backend.repository.MemberRepository;
import com.gym.backend.repository.MeasurementRepository;
import com.gym.backend.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class MeasurementServiceTest {

    @Mock
    private MeasurementRepository measurementRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MemberCoachRepository memberCoachRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PlanService planService;

    @InjectMocks
    private MeasurementService measurementService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void listShouldUseCoachScopedQuery() {
        SecurityContextHolder.getContext()
                .setAuthentication(new TestingAuthenticationToken("11", null, "ROLE_COACH"));
        PageRequest pageable = PageRequest.of(0, 10);
        Measurement measurement = measurement(100L, 200L, "王小明", "2026-03-10");

        when(measurementRepository.findAccessiblePageForCoach(11L, "active", "报", null, null, pageable))
                .thenReturn(new PageImpl<>(List.of(measurement), pageable, 1));

        Page<MeasurementListItem> result = measurementService.list(1, 10, "报", null, null);

        assertEquals(1, result.getTotalElements());
        assertEquals(100L, result.getContent().get(0).getId());
        assertEquals("王小明", result.getContent().get(0).getMemberName());
        verify(measurementRepository).findAccessiblePageForCoach(11L, "active", "报", null, null, pageable);
        verify(measurementRepository, never()).findAll(any(PageRequest.class));
        verify(measurementRepository, never()).findByMember_NameContainingOrMember_PhoneContaining(any(), any(), any());
    }

    @Test
    void listShouldUseMemberScopedQuery() {
        SecurityContextHolder.getContext()
                .setAuthentication(new TestingAuthenticationToken("21", null, "ROLE_MEMBER"));
        PageRequest pageable = PageRequest.of(0, 10);
        Measurement measurement = measurement(101L, 201L, "李会员", "2026-03-11");

        when(measurementRepository.findAccessiblePageForMember(21L, null, null, null, pageable))
                .thenReturn(new PageImpl<>(List.of(measurement), pageable, 1));

        Page<MeasurementListItem> result = measurementService.list(1, 10, "   ", null, null);

        assertEquals(1, result.getContent().size());
        assertEquals("李会员", result.getContent().get(0).getMemberName());
        verify(measurementRepository).findAccessiblePageForMember(21L, null, null, null, pageable);
    }

    @Test
    void listShouldSupportSingleEndedDateRangeForAdmin() {
        SecurityContextHolder.getContext()
                .setAuthentication(new TestingAuthenticationToken("1", null, "ROLE_ADMIN"));
        PageRequest pageable = PageRequest.of(0, 10);
        LocalDate from = LocalDate.parse("2026-03-01");

        when(measurementRepository.findAccessiblePageForAdmin(null, from, null, pageable))
                .thenReturn(Page.empty(pageable));

        Page<MeasurementListItem> result = measurementService.list(1, 10, null, from, null);

        assertEquals(0, result.getTotalElements());
        verify(measurementRepository).findAccessiblePageForAdmin(null, from, null, pageable);
        verify(measurementRepository, never()).findByDateBetween(any(), any(), any());
        verify(measurementRepository, never()).findAll(eq(pageable));
    }

    @Test
    void exportCsvShouldIncludeBomAndAccessibleRows() {
        SecurityContextHolder.getContext()
                .setAuthentication(new TestingAuthenticationToken("1", null, "ROLE_ADMIN"));

        Measurement measurement = measurement(100L, 200L, "王小明", "2026-03-10");
        measurement.setBmi(21.3);
        measurement.setWaistline(74.0);

        when(measurementRepository.findAll()).thenReturn(List.of(measurement));

        String csv = measurementService.exportCsv(null, null);

        assertTrue(csv.startsWith("\uFEFFmemberId,date,weight,bodyFat,muscleMass,bmi,waistline"));
        assertTrue(csv.contains("200,2026-03-10,60.5,22.1,41.2,21.3,74.0"));
        verify(measurementRepository).findAll();
    }

    private Measurement measurement(Long measurementId, Long memberId, String memberName, String date) {
        Member member = new Member();
        member.setId(memberId);
        member.setName(memberName);

        Measurement measurement = new Measurement();
        measurement.setId(measurementId);
        measurement.setMember(member);
        measurement.setDate(LocalDate.parse(date));
        measurement.setWeight(60.5);
        measurement.setBodyFat(22.1);
        measurement.setMuscleMass(41.2);
        return measurement;
    }
}
