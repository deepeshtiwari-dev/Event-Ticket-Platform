
package com.raghav.eventticketplatform.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class RegisteringDTO {
    private String username;
    private String password;
    private String role;
}
