package com.petrecostin.library.member;

import com.petrecostin.library.common.ConflictException;
import com.petrecostin.library.common.NotFoundException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MemberService {

    private final MemberRepository members;
    private final Clock clock;

    public MemberService(MemberRepository members, Clock clock) {
        this.members = members;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Page<Member> list(Pageable pageable) {
        return members.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Member get(Long id) {
        return members.findById(id).orElseThrow(() -> new NotFoundException("Member", id));
    }

    public Member register(MemberDtos.Request req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        if (members.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("A member with email " + email + " already exists");
        }
        return members.save(new Member(req.name().trim(), email, LocalDate.now(clock)));
    }
}
