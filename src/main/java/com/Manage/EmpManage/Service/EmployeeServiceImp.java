package com.Manage.EmpManage.Service;

import com.Manage.EmpManage.Model.Employee;
import com.Manage.EmpManage.dto.EmployeeDto;
import com.Manage.EmpManage.dto.RegisterEmployeeDto;
import com.Manage.EmpManage.mapper.EmployeeMapper;
import com.Manage.EmpManage.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImp implements IEmployeeService, UserDetailsService {

    private final EmployeeRepository empRepository;

    private final PasswordEncoder encoder;

    @Override
    public void create(RegisterEmployeeDto dto) {

        empRepository.save(EmployeeMapper.fromRegisterDto(dto, encoder.encode(dto.getPassword())));
    }

    @Override
    public List<EmployeeDto> getAll() {
        return empRepository
                .findAll()
                .stream()
                .map(EmployeeMapper::toDto)
                .toList();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Employee user = empRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                user.getAuthorities()
                        .stream()
                        .map(emp->new SimpleGrantedAuthority("ROLE_" + emp.getRole().name())
                        ).toList()

        );
    }
}
