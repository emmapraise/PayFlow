package org.example.account.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserRegisteredEvent {
    private String userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
}
