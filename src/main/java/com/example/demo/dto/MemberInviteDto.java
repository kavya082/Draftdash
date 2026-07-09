package com.example.demo.dto;

import com.example.demo.model.MemberRole;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberInviteDto {
    @NotNull
    private Long userId;

    @NotNull
    private MemberRole memberRole;
}
