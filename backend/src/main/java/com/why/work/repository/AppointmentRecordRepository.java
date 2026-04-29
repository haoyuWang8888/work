package com.why.work.repository;

import com.why.work.entity.AppointmentRecord;
import com.why.work.entity.AppointmentStatus;
import java.util.List;
import java.util.Optional;
import javax.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRecordRepository extends JpaRepository<AppointmentRecord, Long> {

    @Query("select count(a) from AppointmentRecord a where a.patientProfile.id = :patientProfileId and a.department.id = :departmentId and a.visitDate = :visitDate and a.activeBooking = 1")
    long countActiveSameDayAppointment(@Param("patientProfileId") Long patientProfileId,
                                       @Param("departmentId") Long departmentId,
                                       @Param("visitDate") java.time.LocalDate visitDate);

    @EntityGraph(attributePaths = {"patientProfile", "department", "doctor", "scheduleSlot"})
    @Query("select a from AppointmentRecord a where a.user.id = :userId order by a.createdAt desc")
    List<AppointmentRecord> findAllByUserId(@Param("userId") Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from AppointmentRecord a join fetch a.scheduleSlot s join fetch a.doctor d join fetch a.department dep join fetch a.patientProfile p where a.id = :id and a.user.id = :userId")
    Optional<AppointmentRecord> findLockedOwnedById(@Param("id") Long id, @Param("userId") Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from AppointmentRecord a join fetch a.scheduleSlot s where a.id = :id")
    Optional<AppointmentRecord> findLockedById(@Param("id") Long id);

    long countByVisitDateAndStatus(java.time.LocalDate visitDate, AppointmentStatus status);

    @Query(value = "select d.name, count(*) total from appointment_record a join department d on a.department_id = d.id where a.status <> 'CANCELLED' group by d.id, d.name order by total desc limit 5", nativeQuery = true)
    List<Object[]> findHotDepartments();

    @Query(value = "select date_format(visit_date, '%Y-%m-%d') visitDay, count(*) total from appointment_record where status <> 'CANCELLED' group by visit_date order by visit_date desc limit 7", nativeQuery = true)
    List<Object[]> findRecentDailyVolume();

    long countByPatientProfileId(Long patientProfileId);
}
