package service;

import dto.request.CreateEmployeeRequest;
import dto.response.EmployeeResponse;
import enums.Role;
//import exception.ResourceNotFoundException;
//import exception.UnauthorizedActionException;
import model.Employee;
import model.LeaveBalance;
import model.LeaveType;
import org.springframework.beans.factory.annotation.Autowired;
import repository.EmployeeRepository;
//import repository.LeaveBalanceRepository;
//import repository.LeaveTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.LeaveBalanceRepository;
import repository.LeaveTypeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    @Autowired
    private final EmployeeRepository employeeRepository;
    @Autowired
    private final LeaveTypeRepository leaveTypeRepository;
    @Autowired
    private final LeaveBalanceRepository leaveBalanceRepository;
    @Autowired
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAllEmployees(Pageable pageable) {
        return employeeRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional
    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new UnauthorizedActionException("Email already exists");
        }

        Employee employee = new Employee();
        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setPassword(passwordEncoder.encode(request.getPassword()));
        employee.setDepartment(request.getDepartment());
        employee.setDesignation(request.getDesignation());
        employee.setJoiningDate(request.getJoiningDate());
        employee.setRole(request.getRole());
        employee.setEmploymentType(request.getEmploymentType());
        employee.setActive(request.getActive());

        // Set manager if provided
        if (request.getManagerId() != null) {
            Employee manager = employeeRepository.findById(request.getManagerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager not found"));
            employee.setManager(manager);
        }

        // Generate employee code
        employee.setEmployeeCode(generateEmployeeCode());

        Employee saved = employeeRepository.save(employee);

        // Initialize leave balances for all leave types
        initializeLeaveBalances(saved);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployee(Authentication authentication, Long id) {
        String currentUserEmail = authentication.getName();
        Employee currentUser = employeeRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        // Check access: own profile, HR, or Admin
        if (!employee.getId().equals(currentUser.getId()) &&
                !currentUser.getRole().equals(Role.HR) &&
                !currentUser.getRole().equals(Role.ADMIN)) {
            throw new UnauthorizedActionException("Access denied");
        }

        return toResponse(employee);
    }

    @Transactional
    public EmployeeResponse updateEmployee(Long id, CreateEmployeeRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setDepartment(request.getDepartment());
        employee.setDesignation(request.getDesignation());
        employee.setRole(request.getRole());
        employee.setEmploymentType(request.getEmploymentType());
        employee.setActive(request.getActive());

        if (request.getManagerId() != null) {
            Employee manager = employeeRepository.findById(request.getManagerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager not found"));
            employee.setManager(manager);
        }

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            employee.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        Employee updated = employeeRepository.save(employee);
        return toResponse(updated);
    }

    @Transactional
    public void deactivateEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        employee.setActive(false);
        employeeRepository.save(employee);
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getTeam(Long managerId, Pageable pageable) {
        return employeeRepository.findByManagerId(managerId, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getOwnProfile(Authentication authentication) {
        String email = authentication.getName();
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        return toResponse(employee);
    }

    private void initializeLeaveBalances(Employee employee) {
        List<LeaveType> leaveTypes = leaveTypeRepository.findAll();
        int currentYear = java.time.Year.now().getValue();

        for (LeaveType leaveType : leaveTypes) {
            LeaveBalance balance = new LeaveBalance();
            balance.setEmployee(employee);
            balance.setLeaveType(leaveType);
            balance.setYear(currentYear);
            balance.setAllocated(leaveType.getDefaultDaysPerYear());
            balance.setUsed(0f);
            balance.setPending(0f);
            balance.setAvailable((float) leaveType.getDefaultDaysPerYear());
            balance.setCarriedForward(0f);

            leaveBalanceRepository.save(balance);
        }
    }

    private String generateEmployeeCode() {
        long count = employeeRepository.count() + 1;
        return String.format("EMP-%03d", count);
    }

    private EmployeeResponse toResponse(Employee employee) {
        return EmployeeResponse.builder()
                .id(employee.getId())
                .employeeCode(employee.getEmployeeCode())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getEmail())
                .department(employee.getDepartment())
                .designation(employee.getDesignation())
                .joiningDate(employee.getJoiningDate())
                .role(employee.getRole())
                .employmentType(employee.getEmploymentType())
                .managerId(employee.getManager() != null ? employee.getManager().getId() : null)
                .managerName(employee.getManager() != null ?
                        employee.getManager().getFirstName() + " " + employee.getManager().getLastName() : null)
                .active(employee.isActive())
                .build();
    }
}
