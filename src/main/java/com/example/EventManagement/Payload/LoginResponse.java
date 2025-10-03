package com.example.EventManagement.Payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Data
@AllArgsConstructor
public class LoginResponse {

    private String jwtToken;

}
