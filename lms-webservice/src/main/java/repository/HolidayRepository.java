package repository;

import model.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HolidayRepository extends JpaRepository<Holiday, Long> {

    @Query("""
        SELECT h FROM Holiday h
        WHERE YEAR(h.date) = :year
        ORDER BY h.date
    """)
    List<Holiday> findByYear(@Param("year") Integer year);

    @Query("""
        SELECT h FROM Holiday h
        WHERE h.date BETWEEN :startDate AND :endDate
        ORDER BY h.date
    """)
    List<Holiday> findByDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT COUNT(h) > 0 FROM Holiday h
        WHERE h.date = :date
    """)
    boolean isHoliday(@Param("date") LocalDate date);
}
