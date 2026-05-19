package com.pogodaevmikhail.courseplatform.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PogodaevMikhailAuthResponse {
    private String token;
    private String username;
    private String email;
    private String role;
}
