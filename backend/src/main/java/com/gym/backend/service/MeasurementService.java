package com.gym.backend.service;

import com.gym.backend.domain.Measurement;
import com.gym.backend.domain.Member;
import com.gym.backend.domain.User;
import com.alibaba.excel.EasyExcel;
import com.gym.backend.dto.measurement.MeasurementCreateRequest;
import com.gym.backend.dto.measurement.MeasurementImportResult;
import com.gym.backend.dto.measurement.MeasurementImportRow;
import com.gym.backend.dto.measurement.MeasurementListItem;
import com.gym.backend.dto.measurement.MeasurementUpdateRequest;
import com.gym.backend.repository.MemberCoachRepository;
import com.gym.backend.repository.MemberRepository;
import com.gym.backend.repository.MeasurementRepository;
import com.gym.backend.repository.UserRepository;
import com.gym.backend.security.SecurityUtils;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class MeasurementService {
    private final MeasurementRepository measurementRepository;
    private final MemberRepository memberRepository;
    private final MemberCoachRepository memberCoachRepository;
    private final UserRepository userRepository;
    private final PlanService planService;

    public MeasurementService(MeasurementRepository measurementRepository,
                              MemberRepository memberRepository,
                              MemberCoachRepository memberCoachRepository,
                              UserRepository userRepository,
                              PlanService planService) {
        this.measurementRepository = measurementRepository;
        this.memberRepository = memberRepository;
        this.memberCoachRepository = memberCoachRepository;
        this.userRepository = userRepository;
        this.planService = planService;
    }

    public Page<MeasurementListItem> list(int page, int size, String keyword, LocalDate from, LocalDate to) {
        PageRequest pageable = PageRequest.of(page - 1, size);
        String normalizedKeyword = keyword == null ? null : keyword.trim();
        if (normalizedKeyword != null && normalizedKeyword.isEmpty()) {
            normalizedKeyword = null;
        }
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Page<Measurement> measurements;
        if (SecurityUtils.isAdmin()) {
            measurements = measurementRepository.findAccessiblePageForAdmin(normalizedKeyword, from, to, pageable);
        } else if (SecurityUtils.isCoach()) {
            if (currentUserId == null) {
                throw new IllegalArgumentException("鏃犳硶璇嗗埆褰撳墠鐢ㄦ埛");
            }
            measurements =
                    measurementRepository.findAccessiblePageForCoach(currentUserId, "active", normalizedKeyword, from, to, pageable);
        } else if (SecurityUtils.isMember()) {
            if (currentUserId == null) {
                throw new IllegalArgumentException("鏃犳硶璇嗗埆褰撳墠鐢ㄦ埛");
            }
            measurements = measurementRepository.findAccessiblePageForMember(currentUserId, normalizedKeyword, from, to, pageable);
        } else {
            throw new IllegalArgumentException("鏃犳潈闄愯闂浣撴祴鏁版嵁");
        }
        return measurements.map(m -> {
            return new MeasurementListItem(
                    m.getId(),
                    m.getMember().getId(),
                    m.getMember().getName(),
                    m.getCreatedBy() != null ? m.getCreatedBy().getId() : null,
                    m.getDate().format(DateTimeFormatter.ISO_DATE),
                    m.getWeight(),
                    m.getBodyFat(),
                    m.getMuscleMass()
            );
        });
    }

    public Long create(MeasurementCreateRequest request) {
        Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new IllegalArgumentException("会员不存在"));
        validateAccess(member, SecurityUtils.getCurrentUserId());
        Measurement measurement = new Measurement();
        measurement.setMember(member);
        measurement.setCreatedBy(resolveCreator(null));
        measurement.setDate(request.getDate());
        measurement.setWeight(request.getWeight());
        measurement.setBodyFat(request.getBodyFat());
        measurement.setMuscleMass(request.getMuscleMass());
        measurement.setBmi(request.getBmi());
        measurement.setWaistline(request.getWaistline());
        Measurement saved = measurementRepository.save(measurement);
        planService.syncPlanReferencesForMember(member.getId());
        return saved.getId();
    }

    public List<MeasurementListItem> listMemberMeasurements(Long memberId) {
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new IllegalArgumentException("会员不存在"));
        validateAccess(member, SecurityUtils.getCurrentUserId());
        return measurementRepository.findByMemberOrderByDateDesc(member).stream()
                .map(m -> new MeasurementListItem(
                        m.getId(),
                        memberId,
                        member.getName(),
                        m.getCreatedBy() != null ? m.getCreatedBy().getId() : null,
                        m.getDate().format(DateTimeFormatter.ISO_DATE),
                        m.getWeight(),
                        m.getBodyFat(),
                        m.getMuscleMass()
                ))
                .collect(Collectors.toList());
    }

    public boolean update(Long id, MeasurementUpdateRequest request) {
        Measurement measurement = measurementRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("体测记录不存在"));
        if (request.getDate() != null) measurement.setDate(request.getDate());
        if (request.getWeight() != null) measurement.setWeight(request.getWeight());
        if (request.getBodyFat() != null) measurement.setBodyFat(request.getBodyFat());
        if (request.getMuscleMass() != null) measurement.setMuscleMass(request.getMuscleMass());
        if (request.getBmi() != null) measurement.setBmi(request.getBmi());
        if (request.getWaistline() != null) measurement.setWaistline(request.getWaistline());
        measurementRepository.save(measurement);
        planService.syncPlanReferencesForMember(measurement.getMember().getId());
        return true;
    }

    public boolean delete(Long id) {
        Measurement measurement = measurementRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("体测记录不存在"));
        validateAccess(measurement.getMember(), SecurityUtils.getCurrentUserId());
        Long memberId = measurement.getMember().getId();
        measurementRepository.deleteById(id);
        planService.syncPlanReferencesForMember(memberId);
        return true;
    }

    public MeasurementImportResult importCsv(InputStream inputStream) {
        int success = 0;
        int fail = 0;
        List<String> errors = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.toLowerCase().contains("memberid")) {
                    continue;
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] columns = line.split(",");
                if (columns.length < 6) {
                    fail++;
                    errors.add("第 " + lineNumber + " 行字段不足");
                    continue;
                }
                try {
                    Long memberId = Long.valueOf(columns[0].trim());
                    Member member = memberRepository.findById(memberId)
                            .orElseThrow(() -> new IllegalArgumentException("会员不存在"));
                    validateAccess(member, SecurityUtils.getCurrentUserId());
                    Measurement measurement = new Measurement();
                    measurement.setMember(member);
                    measurement.setCreatedBy(resolveCreator(null));
                    measurement.setDate(LocalDate.parse(columns[1].trim()));
                    measurement.setWeight(Double.valueOf(columns[2].trim()));
                    measurement.setBodyFat(Double.valueOf(columns[3].trim()));
                    measurement.setMuscleMass(Double.valueOf(columns[4].trim()));
                    measurement.setBmi(columns[5].trim().isEmpty() ? null : Double.valueOf(columns[5].trim()));
                    measurement.setWaistline(columns.length > 6 && !columns[6].trim().isEmpty() ? Double.valueOf(columns[6].trim()) : null);
                    measurementRepository.save(measurement);
                    planService.syncPlanReferencesForMember(member.getId());
                    success++;
                } catch (Exception ex) {
                    fail++;
                    errors.add("第 " + lineNumber + " 行导入失败: " + ex.getMessage());
                }
            }
        } catch (Exception ex) {
            throw new IllegalArgumentException("CSV 解析失败: " + ex.getMessage());
        }
        return new MeasurementImportResult(success, fail, errors);
    }

    public MeasurementImportResult importExcel(InputStream inputStream) {
        int success = 0;
        int fail = 0;
        List<String> errors = new ArrayList<>();
        try {
            List<MeasurementImportRow> rows = EasyExcel.read(inputStream)
                    .head(MeasurementImportRow.class)
                    .sheet()
                    .doReadSync();
            int index = 1;
            for (MeasurementImportRow row : rows) {
                index++;
                try {
                    if (row.getMemberId() == null || row.getDate() == null) {
                        throw new IllegalArgumentException("memberId/date 为空");
                    }
                    Member member = memberRepository.findById(row.getMemberId())
                            .orElseThrow(() -> new IllegalArgumentException("会员不存在"));
                    validateAccess(member, SecurityUtils.getCurrentUserId());
                    Measurement measurement = new Measurement();
                    measurement.setMember(member);
                    measurement.setCreatedBy(resolveCreator(null));
                    measurement.setDate(row.getDate());
                    measurement.setWeight(row.getWeight());
                    measurement.setBodyFat(row.getBodyFat());
                    measurement.setMuscleMass(row.getMuscleMass());
                    measurement.setBmi(row.getBmi());
                    measurement.setWaistline(row.getWaistline());
                    measurementRepository.save(measurement);
                    planService.syncPlanReferencesForMember(member.getId());
                    success++;
                } catch (Exception ex) {
                    fail++;
                    errors.add("第 " + index + " 行导入失败: " + ex.getMessage());
                }
            }
        } catch (Exception ex) {
            throw new IllegalArgumentException("Excel 解析失败: " + ex.getMessage());
        }
        return new MeasurementImportResult(success, fail, errors);
    }

    public String exportCsv(LocalDate from, LocalDate to) {
        List<Measurement> measurements = (from != null && to != null)
                ? measurementRepository.findByDateBetween(from, to)
                : measurementRepository.findAll();
        StringBuilder builder = new StringBuilder();
        builder.append('\uFEFF');
        builder.append("memberId,date,weight,bodyFat,muscleMass,bmi,waistline\n");
        Long currentUserId = SecurityUtils.getCurrentUserId();
        for (Measurement measurement : measurements) {
            if (!canAccess(measurement.getMember(), currentUserId)) {
                continue;
            }
            builder.append(measurement.getMember().getId()).append(',')
                    .append(measurement.getDate()).append(',')
                    .append(measurement.getWeight()).append(',')
                    .append(measurement.getBodyFat()).append(',')
                    .append(measurement.getMuscleMass()).append(',')
                    .append(measurement.getBmi() == null ? "" : measurement.getBmi()).append(',')
                    .append(measurement.getWaistline() == null ? "" : measurement.getWaistline())
                    .append("\n");
        }
        return builder.toString();
    }

    private User resolveCreator(Long createdById) {
        Long creatorId = createdById != null ? createdById : SecurityUtils.getCurrentUserId();
        if (creatorId == null) {
            throw new IllegalArgumentException("无法识别创建人");
        }
        return userRepository.findById(creatorId)
                .orElseThrow(() -> new IllegalArgumentException("创建人不存在"));
    }

    private void validateAccess(Member member, Long currentUserId) {
        if (SecurityUtils.isAdmin()) {
            return;
        }
        if (SecurityUtils.isCoach()) {
            boolean linked = currentUserId != null
                    && (memberCoachRepository.existsByMember_IdAndCoach_IdAndStatus(member.getId(), currentUserId, "active")
                    || currentUserId.equals(member.getCoachId()));
            if (!linked) {
                throw new IllegalArgumentException("无权限访问该会员的体测数据");
            }
            return;
        }
        if (SecurityUtils.isMember()) {
            if (member.getUserId() == null || !member.getUserId().equals(currentUserId)) {
                throw new IllegalArgumentException("无权限访问该会员的体测数据");
            }
            return;
        }
        throw new IllegalArgumentException("无权限访问该会员的体测数据");
    }

    private boolean canAccess(Member member, Long currentUserId) {
        if (SecurityUtils.isAdmin()) {
            return true;
        }
        if (SecurityUtils.isCoach()) {
            return currentUserId != null
                    && (memberCoachRepository.existsByMember_IdAndCoach_IdAndStatus(member.getId(), currentUserId, "active")
                    || currentUserId.equals(member.getCoachId()));
        }
        if (SecurityUtils.isMember()) {
            return member.getUserId() != null && member.getUserId().equals(currentUserId);
        }
        return false;
    }
}
