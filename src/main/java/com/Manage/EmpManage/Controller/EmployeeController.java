package com.Manage.EmpManage.Controller;
import com.Manage.EmpManage.Service.IEmployeeService;
import com.Manage.EmpManage.dto.EmployeeDto;
import com.Manage.EmpManage.dto.RegisterEmployeeDto;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/Employee/api")
@RequiredArgsConstructor
@CrossOrigin("*")
@Slf4j
public class EmployeeController {

    private final IEmployeeService empservice;
    private final AuthenticationManager authenticationManager;


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<?> getAllEmp(@AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails.getUsername();  // typically email or login name
        String message = "Hello Admin " + username + ", here are all employees.";

        List<EmployeeDto> employees = empservice.getAll();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", message);
        response.put("data", employees);

        return ResponseEntity.ok(response);

    }


    @PreAuthorize("hasRole('USER')")
    @GetMapping("/user")
    public String userEndpoint() {
        return "Hello, USER!";
    }


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public String adminEndpoint() {
        return "Hello, ADMIN!";
    }


    @PermitAll
    @PostMapping("/register")
    public ResponseEntity<String> createEmp(@Valid @RequestBody RegisterEmployeeDto dto) {
        empservice.create(dto);
        log.info("User registered successfully: {}", dto.getEmail());
        return ResponseEntity.ok("Employee registered successfully");
    }

    @GetMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        if (authentication != null) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
            return ResponseEntity.ok("User " + authentication.getName() + " logged out successfully.");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No user is currently logged in.");
        }
    }

    @PermitAll
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody RegisterEmployeeDto dto) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            log.info("Login successful for {}", dto.getEmail());
            return ResponseEntity.ok("Login successful for " + dto.getEmail());
        } catch (Exception e) {
            log.error("Login failed for {}: {}", dto.getEmail(), e.getMessage());
            return ResponseEntity.status(401).body("Invalid credentials");
        }

    }

}

