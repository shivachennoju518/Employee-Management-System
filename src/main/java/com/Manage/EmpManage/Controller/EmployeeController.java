package com.Manage.EmpManage.Controller;

import com.Manage.EmpManage.Service.IEmployeeService;
import com.Manage.EmpManage.dto.EmployeeDto;
import com.Manage.EmpManage.dto.RegisterEmployeeDto;
import com.Manage.EmpManage.dto.LoginRequest;
import com.Manage.EmpManage.dto.LoginResponse;
import com.Manage.EmpManage.jwt.JwtUtils;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/Employee/api")
@RequiredArgsConstructor
@CrossOrigin("*")
@Slf4j
public class EmployeeController {

    private final IEmployeeService empservice;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    // ----- Protected APIs -----

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<?> getAllEmp(@AuthenticationPrincipal UserDetails userDetails) {
        String username = (userDetails != null) ? userDetails.getUsername() : "unknown";

        List<EmployeeDto> employees = empservice.getAll();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Hello Admin " + username + ", here are all employees.");
        response.put("data", employees);

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/user")
    public ResponseEntity<?> userEndpoint(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                Map.of("message", "Hello, USER!", "user", userDetails != null ? userDetails.getUsername() : null)
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public ResponseEntity<?> adminEndpoint(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                Map.of("message", "Hello, ADMIN!", "user", userDetails != null ? userDetails.getUsername() : null)
        );
    }

    // ----- Public APIs -----

    @PermitAll
    @PostMapping("/register")
    public ResponseEntity<?> createEmp(@Valid @RequestBody RegisterEmployeeDto dto) {
        empservice.create(dto);
        log.info("User registered successfully: {}", dto.getEmail());
        return ResponseEntity.ok(Map.of("message", "Employee registered successfully"));
    }

    // JWT login: returns token + roles. This is your MAIN login now.
    @PermitAll
    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(), // email or username
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            String jwtToken = jwtUtils.generateToken(userDetails.getUsername());

            List<String> roles = userDetails.getAuthorities().stream()
                    .map(item -> item.getAuthority())
                    .collect(Collectors.toList());

            LoginResponse response = new LoginResponse(userDetails.getUsername(), roles, jwtToken);

            return ResponseEntity.ok(response);

        } catch (AuthenticationException exception) {
            log.warn("Bad credentials for {} : {}", loginRequest.getUsername(), exception.getMessage());
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("message", "Bad credentials");
            map.put("status", false);
            return new ResponseEntity<>(map, HttpStatus.UNAUTHORIZED);
        }
    }

    // For JWT apps, "logout" is basically client-side (drop token). This is just info.
    @GetMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        // with stateless JWT, server doesn't track sessions; client must delete token
        return ResponseEntity.ok(Map.of("message", "For JWT logout, just discard the token on client side."));
    }
}
