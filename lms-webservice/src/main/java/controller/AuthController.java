//package controller;
//
//import com.company.leavemanagement.dto.request.LoginRequest;
//import com.company.leavemanagement.dto.response.AuthResponse;
//import com.company.leavemanagement.service.AuthService;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.Authentication;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api/auth")
//@RequiredArgsConstructor
//public class AuthController {
//
//    private final AuthService authService;
//
//    @PostMapping("/login")
//    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
//        return ResponseEntity.ok(authService.login(request));
//    }
//
//    @PostMapping("/logout")
//    public ResponseEntity<Void> logout(Authentication authentication) {
//        authService.logout(authentication.getName());
//        return ResponseEntity.ok().build();
//    }
//
//    @PostMapping("/refresh")
//    public ResponseEntity<AuthResponse> refreshToken(@RequestBody String refreshToken) {
//        return ResponseEntity.ok(authService.refreshToken(refreshToken));
//    }
//
//    @PostMapping("/change-password")
//    public ResponseEntity<Void> changePassword(
//            Authentication authentication,
//            @RequestBody String newPassword) {
//        authService.changePassword(authentication.getName(), newPassword);
//        return ResponseEntity.ok().build();
//    }
//}
