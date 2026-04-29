package com.why.work.repository;

import com.why.work.entity.ScheduleSlot;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import javax.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ScheduleSlotRepository extends JpaRepository<ScheduleSlot, Long> {

    @EntityGraph(attributePaths = {"doctor", "doctor.department"})
    List<ScheduleSlot> findByDoctorIdAndScheduleDateBetweenOrderByScheduleDateAscTimePeriodAsc(Long doctorId, LocalDate startDate, LocalDate endDate);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ScheduleSlot s join fetch s.doctor d join fetch d.department where s.id = :id")
    Optional<ScheduleSlot> findLockedWithDoctorById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"doctor", "doctor.department"})
    @Query("select s from ScheduleSlot s where (:doctorId is null or s.doctor.id = :doctorId) order by s.scheduleDate asc, s.timePeriod asc")
    List<ScheduleSlot> searchForAdmin(@Param("doctorId") Long doctorId);
}
