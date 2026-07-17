package controller;

import dto.request.ApprovalRequest;
import dto.request.LeaveRequestDto;
import dto.response.LeaveRequestResponse;
import enums.LeaveStatus;
import service.LeaveRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/leave-requests")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;

    @PostMapping
    public ResponseEntity<LeaveRequestResponse> applyForLeave(
            Authentication authentication,
            @Valid @RequestBody LeaveRequestDto request) {
        return ResponseEntity.ok(leaveRequestService.applyForLeave(authentication, request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<Page<LeaveRequestResponse>> getAllLeaveRequests(
            @RequestParam(required = false) LeaveStatus status,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Long leaveTypeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Pageable pageable) {
        return ResponseEntity.ok(leaveRequestService.getAllLeaveRequests(
                status, employeeId, department, leaveTypeId, from, to, pageable));
    }

    @GetMapping("/my")
    public ResponseEntity<Page<LeaveRequestResponse>> getMyLeaveRequests(
            Authentication authentication,
            Pageable pageable) {
        return ResponseEntity.ok(leaveRequestService.getMyLeaveRequests(authentication, pageable));
    }

    @GetMapping("/team")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR')")
    public ResponseEntity<Page<LeaveRequestResponse>> getTeamLeaveRequests(
            Authentication authentication,
            Pageable pageable) {
        return ResponseEntity.ok(leaveRequestService.getTeamLeaveRequests(authentication, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeaveRequestResponse> getLeaveRequest(
            Authentication authentication,
            @PathVariable Long id) {
        return ResponseEntity.ok(leaveRequestService.getLeaveRequest(authentication, id));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<LeaveRequestResponse> cancelLeaveRequest(
            Authentication authentication,
            @PathVariable Long id) {
        return ResponseEntity.ok(leaveRequestService.cancelLeaveRequest(authentication, id));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR')")
    public ResponseEntity<LeaveRequestResponse> approveLeaveRequest(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ApprovalRequest request) {
        return ResponseEntity.ok(leaveRequestService.approveLeaveRequest(authentication, id, request));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR')")
    public ResponseEntity<LeaveRequestResponse> rejectLeaveRequest(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ApprovalRequest request) {
        return ResponseEntity.ok(leaveRequestService.rejectLeaveRequest(authentication, id, request));
    }
}
