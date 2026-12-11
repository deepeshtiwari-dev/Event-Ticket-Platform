package com.raghav.eventticketplatform.Controller;

import com.raghav.eventticketplatform.DTO.LoginDTO;
import com.raghav.eventticketplatform.DTO.RegisteringDTO;
import com.raghav.eventticketplatform.DTO.RegistrationResponse;
import com.raghav.eventticketplatform.Entity.Users;
import com.raghav.eventticketplatform.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestController
@RequestMapping("/auth")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(@RequestBody RegisteringDTO dto) {
        if (dto == null || dto.getUsername() == null || dto.getUsername().isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "Username is required");
        }

        String username = dto.getUsername().trim();
        if (username.length() < 3 || username.length() > 50) {
            throw new ResponseStatusException(BAD_REQUEST, "Username must contain 3 to 50 characters");
        }

        if (dto.getPassword() == null || dto.getPassword().length() < 8) {
            throw new ResponseStatusException(BAD_REQUEST, "Password must contain at least 8 characters");
        }

        dto.setUsername(username);
        Users user = userService.register(dto);

        RegistrationResponse response = new RegistrationResponse(
                user.getUserId(),
                user.getUsername(),
                user.getRoles(),
                user.isEnabled(),
                user.getCreatedAt()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginDTO dto) {
        return new ResponseEntity<>(userService.verify(dto), HttpStatus.OK);
    }
}
