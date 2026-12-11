package com.petrecostin.library.member;

import com.petrecostin.library.common.PageResponse;
import com.petrecostin.library.loan.LoanDtos;
import com.petrecostin.library.loan.LoanService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService members;
    private final LoanService loans;

    public MemberController(MemberService members, LoanService loans) {
        this.members = members;
        this.loans = loans;
    }

    @GetMapping
    public PageResponse<MemberDtos.Response> list(@PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return PageResponse.of(members.list(pageable), MemberDtos.Response::from);
    }

    @GetMapping("/{id}")
    public MemberDtos.Response get(@PathVariable Long id) {
        return MemberDtos.Response.from(members.get(id));
    }

    @PostMapping
    public ResponseEntity<MemberDtos.Response> register(@Valid @RequestBody MemberDtos.Request req) {
        Member member = members.register(req);
        return ResponseEntity.created(URI.create("/api/members/" + member.getId()))
                .body(MemberDtos.Response.from(member));
    }

    @GetMapping("/{id}/loans")
    public List<LoanDtos.Response> loans(
            @PathVariable Long id, @RequestParam(defaultValue = "false") boolean activeOnly) {
        return loans.forMember(id, activeOnly);
    }
}
