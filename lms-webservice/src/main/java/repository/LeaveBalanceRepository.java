package repository;

import model.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {

    List<LeaveBalance> findByEmployeeId(Long employeeId);

    Optional<LeaveBalance> findByEmployeeIdAndLeaveTypeIdAndYear(
            Long employeeId, Long leaveTypeId, Integer year
    );

    @Query("""
        SELECT lb FROM LeaveBalance lb
        WHERE lb.employee.id = :employeeId
        AND lb.year = :year
    """)
    List<LeaveBalance> findByEmployeeIdAndYear(
            @Param("employeeId") Long employeeId,
            @Param("year") Integer year
    );

    @Query("""
        SELECT lb FROM LeaveBalance lb
        WHERE lb.employee.id = :employeeId
        AND lb.leaveType.id = :leaveTypeId
    """)
    List<LeaveBalance> findByEmployeeIdAndLeaveTypeId(
            @Param("employeeId") Long employeeId,
            @Param("leaveTypeId") Long leaveTypeId
    );
}
