//package service;
//
//import dto.response.LeaveBalanceResponse;
//import enums.Role;
//import exception.ResourceNotFoundException;
//import exception.UnauthorizedActionException;
//import model.Employee;
//import model.LeaveBalance;
//import repository.EmployeeRepository;
//import repository.LeaveBalanceRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.security.core.Authentication;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//public class LeaveBalanceService {
//
//    private final LeaveBalanceRepository leaveBalanceRepository;
//    private final EmployeeRepository employeeRepository;
//
//    @Transactional(readOnly = true)
//    public List<LeaveBalanceResponse> getMyBalances(Authentication authentication) {
//        String email = authentication.getName();
//        Employee employee = employeeRepository.findByEmail(email)
//                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
//
//        return leaveBalanceRepository.findByEmployeeId(employee.getId())
//                .stream()
//                .map(this::toResponse)
//                .collect(Collectors.toList());
//    }
//
//    @Transactional(readOnly = true)
//    public List<LeaveBalanceResponse> getEmployeeBalance(
//            Authentication authentication, Long employeeId) {
//
//        String currentEmail = authentication.getName();
//        Employee currentUser = employeeRepository.findByEmail(currentEmail)
//                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
//
//        // Check access: HR, Admin, or Manager of the employee
//        Employee targetEmployee = employeeRepository.findById(employeeId)
//                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
//
//        if (!currentUser.getRole().equals(Role.HR) &&
//                !currentUser.getRole().equals(Role.ADMIN) &&
//                !currentUser.getId().equals(targetEmployee.getManager() != null ?
//                        targetEmployee.getManager().getId() : -1L)) {
//            throw new UnauthorizedActionException("Access denied");
//        }
//
//        return leaveBalanceRepository.findByEmployeeId(employeeId)
//                .stream()
//                .map(this::toResponse)
//                .collect(Collectors.toList());
//    }
//
//    @Transactional
//    public LeaveBalanceResponse adjustBalance(
//            Long employeeId, Long leaveTypeId, Integer year, Float adjustment) {
//
//        LeaveBalance balance = leaveBalanceRepository
//                .findByEmployeeIdAndLeaveTypeIdAndYear(employeeId, leaveTypeId, year)
//                .orElseThrow(() -> new ResourceNotFoundException("Leave balance not found"));
//
//        balance.setAllocated(balance.getAllocated() + adjustment);
//        balance.setAvailable(balance.getAvailable() + adjustment);
//
//        LeaveBalance updated = leaveBalanceRepository.save(balance);
//        return toResponse(updated);
//    }
//
//    private LeaveBalanceResponse toResponse(LeaveBalance balance) {
//        return LeaveBalanceResponse.builder()
//                .id(balance.getId())
//                .employeeId(balance.getEmployee().getId())
//                .employeeName(balance.getEmployee().getFirstName() + " " +
//                        balance.getEmployee().getLastName())
//                .leaveTypeId(balance.getLeaveType().getId())
//                .leaveTypeName(balance.getLeaveType().getName())
//                .year(balance.getYear())
//                .allocated(balance.getAllocated())
//                .used(balance.getUsed())
//                .pending(balance.getPending())
//                .available(balance.getAvailable())
//                .carriedForward(balance.getCarriedForward())
//                .build();
//    }
//}
