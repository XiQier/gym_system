package com.gym.backend.service;

import com.gym.backend.domain.Member;
import com.gym.backend.domain.MemberStatus;
import com.gym.backend.dto.member.MemberCreateRequest;
import com.gym.backend.dto.member.MemberDetailResponse;
import com.gym.backend.dto.member.MemberListItem;
import com.gym.backend.dto.member.MemberUpdateRequest;
import com.gym.backend.domain.MemberCoach;
import com.gym.backend.domain.User;
import com.gym.backend.repository.MemberCoachRepository;
import com.gym.backend.repository.MemberRepository;
import com.gym.backend.repository.MeasurementRepository;
import com.gym.backend.repository.UserRepository;
import com.gym.backend.security.SecurityUtils;
import java.time.format.DateTimeFormatter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class MemberService {
    private final MemberRepository memberRepository;
    private final MemberCoachRepository memberCoachRepository;
    private final MeasurementRepository measurementRepository;
    private final UserRepository userRepository;

    public MemberService(MemberRepository memberRepository,
                         MemberCoachRepository memberCoachRepository,
                         MeasurementRepository measurementRepository,
                         UserRepository userRepository) {
        this.memberRepository = memberRepository;
        this.memberCoachRepository = memberCoachRepository;
        this.measurementRepository = measurementRepository;
        this.userRepository = userRepository;
    }

    public Page<MemberListItem> listMembers(int page, int size, String keyword, String status) {
        Page<Member> members;
        PageRequest pageable = PageRequest.of(page - 1, size);
        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean isCoach = SecurityUtils.isCoach();
        boolean isMember = SecurityUtils.isMember();

        if (isMember) {
            members = keyword != null && !keyword.trim().isEmpty()
                    ? memberRepository.findByUserIdAndNameContainingOrUserIdAndPhoneContaining(
                            currentUserId,
                            keyword,
                            currentUserId,
                            keyword,
                            pageable
                    )
                    : memberRepository.findByUserId(currentUserId, pageable);
        } else if (isCoach) {
            if (status != null && !status.equalsIgnoreCase("ALL")) {
                members = memberRepository.findByCoachIdAndStatus(currentUserId, MemberStatus.valueOf(status), pageable);
            } else if (keyword != null && !keyword.trim().isEmpty()) {
                members = memberRepository.findByCoachIdAndNameContainingOrCoachIdAndPhoneContaining(
                        currentUserId,
                        keyword,
                        currentUserId,
                        keyword,
                        pageable
                );
            } else {
                members = memberRepository.findByCoachId(currentUserId, pageable);
            }
        } else {
            if (status != null && !status.equalsIgnoreCase("ALL")) {
                members = memberRepository.findByStatus(MemberStatus.valueOf(status), pageable);
            } else if (keyword != null && !keyword.trim().isEmpty()) {
                members = memberRepository.findByNameContainingOrPhoneContaining(keyword, keyword, pageable);
            } else {
                members = memberRepository.findAll(pageable);
            }
        }
        return members.map(member -> {
            String latest = measurementRepository.findByMemberOrderByDateDesc(member)
                    .stream()
                    .findFirst()
                    .map(m -> m.getDate().format(DateTimeFormatter.ISO_DATE))
                    .orElse(null);
            return new MemberListItem(member.getId(), member.getUserId(), member.getName(), member.getPhone(), member.getLevel(), latest, member.getStatus().name());
        });
    }

    public MemberDetailResponse getDetail(Long id) {
        Member member = memberRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("会员不存在"));
        validateAccess(member);
        MemberDetailResponse response = new MemberDetailResponse();
        response.setId(member.getId());
        response.setUserId(member.getUserId());
        response.setCoachId(member.getCoachId());
        response.setName(member.getName());
        response.setPhone(member.getPhone());
        response.setGender(member.getGender());
        response.setBirthday(member.getBirthday().format(DateTimeFormatter.ISO_DATE));
        response.setLevel(member.getLevel());
        response.setSource(member.getSource());
        response.setGoal(member.getGoal());
        response.setTargetBodyFat(member.getTargetBodyFat());
        response.setHeight(member.getHeight());
        return response;
    }

    public Long create(MemberCreateRequest request) {
        Member member = new Member();
        member.setName(request.getName());
        member.setPhone(request.getPhone());
        member.setGender(request.getGender());
        member.setBirthday(request.getBirthday());
        member.setLevel(request.getLevel());
        member.setSource(request.getSource());
        if (request.getUserId() != null) {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("绑定账号不存在"));
            member.setUserId(user.getId());
        }
        if (SecurityUtils.isCoach()) {
            member.setCoachId(SecurityUtils.getCurrentUserId());
        }
        Member saved = memberRepository.save(member);
        if (saved.getCoachId() != null
                && !memberCoachRepository.existsByMember_IdAndCoach_IdAndStatus(saved.getId(), saved.getCoachId(), "active")) {
            MemberCoach relation = new MemberCoach();
            relation.setMember(saved);
            User coach = userRepository.findById(saved.getCoachId())
                    .orElseThrow(() -> new IllegalArgumentException("教练不存在"));
            relation.setCoach(coach);
            relation.setStatus("active");
            memberCoachRepository.save(relation);
        }
        return saved.getId();
    }

    public boolean update(Long id, MemberUpdateRequest request) {
        Member member = memberRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("会员不存在"));
        validateAccess(member);
        if (request.getName() != null) member.setName(request.getName());
        if (request.getPhone() != null) member.setPhone(request.getPhone());
        if (request.getGoal() != null) member.setGoal(request.getGoal());
        if (request.getTargetBodyFat() != null) member.setTargetBodyFat(request.getTargetBodyFat());
        if (!SecurityUtils.isMember() && request.getLevel() != null) member.setLevel(request.getLevel());
        memberRepository.save(member);
        return true;
    }

    private void validateAccess(Member member) {
        if (SecurityUtils.isAdmin()) {
            return;
        }
        if (SecurityUtils.isCoach()) {
            Long coachId = SecurityUtils.getCurrentUserId();
            if (coachId == null || member.getCoachId() == null || !member.getCoachId().equals(coachId)) {
                throw new IllegalArgumentException("无权限访问该会员");
            }
            return;
        }
        if (SecurityUtils.isMember()) {
            Long userId = SecurityUtils.getCurrentUserId();
            if (member.getUserId() == null || !member.getUserId().equals(userId)) {
                throw new IllegalArgumentException("无权限访问该会员");
            }
            return;
        }
        throw new IllegalArgumentException("无权限访问该会员");
    }
}
