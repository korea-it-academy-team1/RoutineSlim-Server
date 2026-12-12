package org.routineslim.domain.auth.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FindIdDTO {

    // 회원 이름
    private String name;

    // 회원 이메일
    private String email;
}
