//package service;
//
//import dto.request.LoginRequest;
//import dto.response.AuthResponse;
//import com.company.leavemanagement.exception.UnauthorizedActionException;
//import model.Employee;
//import repository.EmployeeRepository;
//import com.company.leavemanagement.security.JwtTokenProvider;
//import lombok.RequiredArgsConstructor;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.BadCredentialsException;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//@Service
//@RequiredArgsConstructor
//public class AuthService {
//
//    private final AuthenticationManager authenticationManager;
//    private final UserDetailsService userDetailsService;
//    private final JwtTokenProvider jwtTokenProvider;
//    private final PasswordEncoder passwordEncoder;
//    private final EmployeeRepository employeeRepository;
//
//    @Transactional(readOnly = true)
//    public AuthResponse login(LoginRequest request) {
//        try {
//            authenticationManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
//            );
//        } catch (Exception e) {
//            throw new BadCredentialsException("Invalid email or password");
//        }
//
//        Employee employee = employeeRepository.findByEmail(request.getEmail())
//                .orElseThrow(() -> new UnauthorizedActionException("Employee not found"));
//
//        String accessToken = jwtTokenProvider.generateToken(employee.getEmail(), employee.getRole().name());
//        String refreshToken = jwtTokenProvider.generateRefreshToken(employee.getEmail());
//
//        return AuthResponse.builder()
//                .accessToken(accessToken)
//                .refreshToken(refreshToken)
//                .tokenType("Bearer")
//                .expiresIn(jwtTokenProvider.getExpirationTime())
//                .email(employee.getEmail())
//                .role(employee.getRole().name())
//                .build();
//    }
//
//    public void logout(String email) {
//        // Optionally invalidate token or add to blacklist
//    }
//
//    public AuthResponse refreshToken(String refreshToken) {
//        String email = jwtTokenProvider.validateAndGetSubject(refreshToken);
//        Employee employee = employeeRepository.findByEmail(email)
//                .orElseThrow(() -> new UnauthorizedActionException("Employee not found"));
//
//        String newAccessToken = jwtTokenProvider.generateToken(email, employee.getRole().name());
//        String newRefreshToken = jwtTokenProvider.generateRefreshToken(email);
//
//        return AuthResponse.builder()
//                .accessToken(newAccessToken)
//                .refreshToken(newRefreshToken)
//                .tokenType("Bearer")
//                .expiresIn(jwtTokenProvider.getExpirationTime())
//                .email(employee.getEmail())
//                .role(employee.getRole().name())
//                .build();
//    }
//
//    @Transactional
//    public void changePassword(String email, String newPassword) {
//        Employee employee = employeeRepository.findByEmail(email)
//                .orElseThrow(() -> new UnauthorizedActionException("Employee not found"));
//
//        employee.setPassword(passwordEncoder.encode(newPassword));
//        employeeRepository.save(employee);
//    }
//}