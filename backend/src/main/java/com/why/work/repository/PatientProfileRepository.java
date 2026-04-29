package com.why.work.repository;

import com.why.work.entity.PatientProfile;
import java.util.List;
import java.util.Optional;
import javax.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientProfileRepository extends JpaRepository<PatientProfile, Long> {

    List<PatientProfile> findByUserIdOrderByCreatedAtDesc(Long userId);

    boolean existsByIdCard(String idCard);

    boolean existsByIdCardAndIdNot(String idCard, Long id);

    Optional<PatientProfile> findByIdAndUserId(Long id, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PatientProfile p where p.id = :id and p.user.id = :userId")
    Optional<PatientProfile> findLockedByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
