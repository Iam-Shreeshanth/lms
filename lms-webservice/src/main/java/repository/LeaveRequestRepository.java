package repository;

import enums.LeaveStatus;
import model.Employee;
import model.LeaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    Page<LeaveRequest> findByEmployeeId(Long employeeId, Pageable pageable);

    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee.manager.id = :managerId")
    Page<LeaveRequest> findByManagerId(Long managerId, Pageable pageable);

    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.status = :status")
    Page<LeaveRequest> findByStatus(LeaveStatus status, Pageable pageable);

    @Query("""
        SELECT lr FROM LeaveRequest lr
        WHERE (:status IS NULL OR lr.status = :status)
        AND (:employeeId IS NULL OR lr.employee.id = :employeeId)
        AND (:department IS NULL OR lr.employee.department = :department)
        AND (:leaveTypeId IS NULL OR lr.leaveType.id = :leaveTypeId)
        AND (:from IS NULL OR lr.startDate >= :from)
        AND (:to IS NULL OR lr.endDate <= :to)
        ORDER BY lr.appliedAt DESC
    """)
    Page<LeaveRequest> findAllByFilters(
            @Param("status") LeaveStatus status,
            @Param("employeeId") Long employeeId,
            @Param("department") String department,
            @Param("leaveTypeId") Long leaveTypeId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable
    );

    @Query("""
        SELECT COUNT(lr) > 0 FROM LeaveRequest lr
        WHERE lr.employee.id = :employeeId
        AND lr.status IN :statuses
        AND (
            (lr.startDate BETWEEN :startDate AND :endDate)
            OR (lr.endDate BETWEEN :startDate AND :endDate)
            OR (lr.startDate <= :startDate AND lr.endDate >= :endDate)
        )
    """)
    boolean hasOverlappingRequest(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("statuses") List<LeaveStatus> statuses
    );

    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee = :employee AND lr.status = :status")
    List<LeaveRequest> findByEmployeeAndStatus(Employee employee, LeaveStatus status);
}
