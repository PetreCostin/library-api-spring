package com.petrecostin.library.member;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public final class MemberDtos {

    private MemberDtos() {
    }

    public record Request(
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Email String email) {
    }

    public record Response(Long id, String name, String email, LocalDate joinedOn) {

        public static Response from(Member m) {
            return new Response(m.getId(), m.getName(), m.getEmail(), m.getJoinedOn());
        }
    }
}
