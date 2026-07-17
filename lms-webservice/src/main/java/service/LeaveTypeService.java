//package service;
//
//import dto.request.LeaveTypeDto;
//import dto.response.LeaveTypeResponse;
//import exception.ResourceNotFoundException;
//import model.LeaveType;
//import repository.LeaveTypeRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//public class LeaveTypeService {
//
//    private final LeaveTypeRepository leaveTypeRepository;
//
//    @Transactional(readOnly = true)
//    public List<LeaveTypeResponse> getAllLeaveTypes() {
//        return leaveTypeRepository.findAll()
//                .stream()
//                .map(this::toResponse)
//                .collect(Collectors.toList());
//    }
//
//    @Transactional
//    public LeaveTypeResponse createLeaveType(LeaveTypeDto request) {
//        LeaveType leaveType = new LeaveType();
//        leaveType.setName(request.getName());
//        leaveType.setCode(request.getCode());
//        leaveType.setDefaultDaysPerYear(request.getDefaultDaysPerYear());
//        leaveType.setCarryForwardAllowed(request.getCarryForwardAllowed());
//        leaveType.setMaxCarryForwardDays(request.getMaxCarryForwardDays());
//        leaveType.setRequiresDocument(request.getRequiresDocument());
//        leaveType.setPaid(request.getPaid());
//
//        LeaveType saved = leaveTypeRepository.save(leaveType);
//        return toResponse(saved);
//    }
//
//    @Transactional
//    public LeaveTypeResponse updateLeaveType(Long id, LeaveTypeDto request) {
//        LeaveType leaveType = leaveTypeRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Leave type not found"));
//
//        leaveType.setName(request.getName());
//        leaveType.setCode(request.getCode());
//        leaveType.setDefaultDaysPerYear(request.getDefaultDaysPerYear());
//        leaveType.setCarryForwardAllowed(request.getCarryForwardAllowed());
//        leaveType.setMaxCarryForwardDays(request.getMaxCarryForwardDays());
//        leaveType.setRequiresDocument(request.getRequiresDocument());
//        leaveType.setPaid(request.getPaid());
//
//        LeaveType updated = leaveTypeRepository.save(leaveType);
//        return toResponse(updated);
//    }
//
//    @Transactional
//    public void deleteLeaveType(Long id) {
//        if (!leaveTypeRepository.existsById(id)) {
//            throw new ResourceNotFoundException("Leave type not found");
//        }
//        leaveTypeRepository.deleteById(id);
//    }
//
//    private LeaveTypeResponse toResponse(LeaveType leaveType) {
//        return LeaveTypeResponse.builder()
//                .id(leaveType.getId())
//                .name(leaveType.getName())
//                .code(leaveType.getCode())
//                .defaultDaysPerYear(leaveType.getDefaultDaysPerYear())
//                .carryForwardAllowed(leaveType.getC
//                        </parameter>
//                        </function>
//                        </tool_call>
