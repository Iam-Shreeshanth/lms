//package service;
//
//import dto.request.ApprovalRequest;
//import dto.request.LeaveRequestDto;
//import dto.response.LeaveRequestResponse;
//import enums.LeaveStatus;
//import enums.Role;
//import exception.InsufficientLeaveBalanceException;
//import exception.ResourceNotFoundException;
//import exception.UnauthorizedActionException;
//import model.Employee;
//import model.LeaveBalance;
//import model.LeaveRequest;
//import model.LeaveType;
//import repository.EmployeeRepository;
//import repository.LeaveBalanceRepository;
//import repository.LeaveRequestRepository;
//import repository.LeaveTypeRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.security.core.Authentication;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//public class LeaveRequestService {
//
//    private final LeaveRequestRepository leaveRequestRepository;
//    private final EmployeeRepository employeeRepository;
//    private final LeaveTypeRepository leaveTypeRepository;
//    private final LeaveBalanceRepository leaveBalanceRepository;
//    private final WorkingDaysCalculator workingDaysCalculator;
//    private final EmailNotificationService emailNotificationService;
//
//    @Transactional
//    public LeaveRequestResponse applyForLeave(Authentication authentication, LeaveRequestDto request) {
//        String email = authentication.getName();
//        Employee employee = employeeRepository.findByEmail(email)
//                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
//
//        LeaveType leaveType = leaveTypeRepository.findById(request.getLeaveTypeId())
//                .orElseThrow(() -> new ResourceNotFoundException("Leave type not found"));
//
//        // Validate dates
//        if (request.getStartDate().isAfter(request.getEndDate())) {
//            throw new UnauthorizedActionException("Start date must be before end date");
//        }
//
//        // Calculate working days (excluding weekends and holidays)
//        int numberOfDays = workingDaysCalculator.calculateWorkingDays(
//                request.getStartDate(), request.getEndDate());
//
//        if (numberOfDays <= 0) {
//            throw new UnauthorizedActionException("No working days in selected range");
//        }
//
//        // Check for overlapping requests
//        if (hasOverlappingRequest(employee, request.getStartDate(), request.getEndDate())) {
//            throw new UnauthorizedActionException("Overlapping leave request already exists");
//        }
//
//        // Check leave balance
//        LeaveBalance balance = getLeaveBalance(employee, leaveType);
//        if (balance.getAvailable() < numberOfDays) {
//            throw new InsufficientLeaveBalanceException(
//                    "Insufficient leave balance. Available: " + balance.getAvailable() +
//                            ", Requested: " + numberOfDays);
//        }
//
//        // Create leave request
//        LeaveRequest leaveRequest = new LeaveRequest();
//        leaveRequest.setEmployee(employee);
//        leaveRequest.setLeaveType(leaveType);
//        leaveRequest.setStartDate(request.getStartDate());
//        leaveRequest.setEndDate(request.getEndDate());
//        leaveRequest.setNumberOfDays(numberOfDays);
//        leaveRequest.setReason(request.getReason());
//        leaveRequest.setDocumentUrl(request.getDocumentUrl());
//        leaveRequest.setStatus(LeaveStatus.PENDING);
//        leaveRequest.setAppliedAt(LocalDateTime.now());
//
//        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);
//
//        // Update pending balance
//        balance.setPending(balance.getPending() + numberOfDays);
//        balance.setAvailable(balance.getAllocated() - balance.getUsed() - balance.getPending());
//        leaveBalanceRepository.save(balance);
//
//        // Notify manager
//        if (employee.getManager() != null) {
//            emailNotificationService.sendLeaveAppliedNotification(
//                    employee.getManager().getEmail(), employee, saved);
//        }
//
//        return toResponse(saved);
//    }
//
//    @Transactional(readOnly = true)
//    public Page<LeaveRequestResponse> getAllLeaveRequests(
//            LeaveStatus status, Long employeeId, String department,
//            Long leaveTypeId, LocalDate from, LocalDate to, Pageable pageable) {
//
//        return leaveRequestRepository.findAllByFilters(
//                status, employeeId, department, leaveTypeId, from, to, pageable);
//    }
//
//    @Transactional(readOnly = true)
//    public Page<LeaveRequestResponse> getMyLeaveRequests(Authentication authentication, Pageable pageable) {
//        String email = authentication.getName();
//        Employee employee = employeeRepository.findByEmail(email)
//                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
//
//        return leaveRequestRepository.findByEmployeeId(employee.getId(), pageable)
//                .map(this::toResponse);
//    }
//
//    @Transactional(readOnly = true)
//    public Page<LeaveRequestResponse> getTeamLeaveRequests(Authentication authentication, Pageable pageable) {
//        String email = authentication.getName();
//        Employee manager = employeeRepository.findByEmail(email)
//                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
//
//        return leaveRequestRepository.findByManagerId(manager.getId(), pageable)
//                .map(this::toResponse);
//    }
//
//    @Transactional(readOnly = true)
//    public LeaveRequestResponse getLeaveRequest(Authentication authentication, Long id) {
//        String currentUserEmail = authentication.getName();
//        Employee currentUser = employeeRepository.findByEmail(currentUserEmail)
//                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
//
//        LeaveRequest request = leaveRequestRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found"));
//
//        // Check access
//        if (!request.getEmployee().getId().equals(currentUser.getId()) &&
//                !isManagerOrHR(currentUser, request.getEmployee())) {
//            throw new UnauthorizedActionException("Access denied");
//        }
//
//        return toResponse(request);
//    }
//
//    @Transactional
//    public LeaveRequestResponse cancelLeaveRequest(Authentication authentication, Long id) {
//        String email = authentication.getName();
//        Employee employee = employeeRepository.findByEmail(email)
//                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
//
//        LeaveRequest request = leaveRequestRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found"));
//
//        // Only employee can cancel own request, and only if pending
//        if (!request.getEmployee().getId().equals(employee.getId())) {
//            throw new UnauthorizedActionException("Can only cancel own leave request");
//        }
//
//        if (request.getStatus() != LeaveStatus.PENDING) {
//            throw new UnauthorizedActionException("Can only cancel pending requests");
//        }
//
//        request.setStatus(LeaveStatus.CANCELLED);
//        leaveRequestRepository.save(request);
//
//        // Update balance
//        LeaveBalance balance = getLeaveBalance(employee, request.getLeaveType());
//        balance.setPending(balance.getPending() - request.getNumberOfDays());
//        balance.setAvailable(balance.getAllocated() - balance.getUsed() - balance.getPending());
//        leaveBalanceRepository.save(balance);
//
//        return toResponse(request);
//    }
//
//    @Transactional
//    public LeaveRequestResponse approveLeaveRequest(
//            Authentication authentication, Long id, ApprovalRequest approvalRequest) {
//
//        return processApproval(authentication, id, approvalRequest, LeaveStatus.APPROVED);
//    }
//
//    @Transactional
//    public LeaveRequestResponse rejectLeaveRequest(
//            Authentication authentication, Long id, ApprovalRequest approvalRequest) {
//
//        return processApproval(authentication, id, approvalRequest, LeaveStatus.REJECTED);
//    }
//
//    private LeaveRequestResponse processApproval(
//            Authentication authentication, Long id, ApprovalRequest approvalRequest, LeaveStatus newStatus) {
//
//        String email = authentication.getName();
//        Employee approver = employeeRepository.findByEmail(email)
//                .orElseThrow(() -> new ResourceNotFoundException("Approver not found"));
//
//        LeaveRequest request = leaveRequestRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found"));
//
//        // Check if approver is manager or HR
//        if (!isManagerOrHR(approver, request.getEmployee()) &&
//                !approver.getRole().equals(Role.ADMIN)) {
//            throw new UnauthorizedActionException("Not authorized to approve/reject this request");
//        }
//
//        if (request.getStatus() != LeaveStatus.PENDING) {
//            throw new UnauthorizedActionException("Request is not pending");
//        }
//
//        // Update request
//        request.setStatus(newStatus);
//        request.setReviewedBy(approver);
//        request.setReviewComment(approvalRequest.getComment());
//        request.setReviewedAt(LocalDateTime.now());
//        leaveRequestRepository.save(request);
//
//        // Update balance
//        LeaveBalance balance = getLeaveBalance(request.getEmployee(), request.getLeaveType());
//        balance.setPending(balance.getPending() - request.getNumberOfDays());
//
//        if (newStatus == LeaveStatus.APPROVED) {
//            balance.setUsed(balance.getUsed() + request.getNumberOfDays());
//        }
//
//        balance.setAvailable(balance.getAllocated() - balance.getUsed() - balance.getPending());
//        leaveBalanceRepository.save(balance);
//
//        // Send notification
//        emailNotificationService.sendLeaveDecisionNotification(
//                request.getEmployee().getEmail(), request, newStatus, approver);
//
//        return toResponse(request);
//    }
//
//    private boolean hasOverlappingRequest(Employee employee, LocalDate startDate, LocalDate endDate) {
//        return leaveRequestRepository.hasOverlappingRequest(
//                employee.getId(), startDate, endDate,
//                List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED));
//    }
//
//    private LeaveBalance getLeaveBalance(Employee employee, LeaveType leaveType) {
//        int year = LocalDate.now().getYear();
//        return leaveBalanceRepository.findByEmployeeIdAndLeaveTypeIdAndYear(
//                        employee.getId(), leaveType.getId(), year)
//                .orElseThrow(() -> new ResourceNotFoundException("Leave balance not found"));
//    }
//
//    private boolean isManagerOrHR(Employee approver, Employee employee) {
//        return approver.getRole().equals(Role.HR) ||
//                approver.getId().equals(employee.getManager() != null ?
//                        employee.getManager().getId() : -1L);
//    }
//
//    private LeaveRequestResponse toResponse(LeaveRequest request) {
//        return LeaveRequestResponse.builder()
//                .id(request.getId())
//                .employeeId(request.getEmployee().getId())
//                .employeeName(request.getEmployee().getFirstName() + " " +
//                        request.getEmployee().getLastName())
//                .employeeCode(request.getEmployee().getEmployeeCode())
//                .leaveTypeId(request.getLeaveType().getId())
//                .leaveTypeName(request.getLeaveType().getName())
//                .startDate(request.getStartDate())
//                .endDate(request.getEndDate())
//                .numberOfDays(request.getNumberOfDays())
//                .reason(request.getReason())
//                .documentUrl(request.getDocumentUrl())
//                .status(request.getStatus())
//                .reviewedBy(request.getReviewedBy() != null ? request.getReviewedBy().getId() : null)
//                .reviewerName(request.getReviewedBy() != null ?
//                        request.getReviewedBy().getFirstName() + " " +
//                                request.getReviewedBy().getLastName() : null)
//                .reviewComment(request.getReviewComment())
//                .appliedAt(request.getAppliedAt())
//                .reviewedAt(request.getReviewedAt())
//                .build();
//    }
//}
