package com.why.work.repository;

import com.why.work.entity.Doctor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    @EntityGraph(attributePaths = "department")
    @Query("select d from Doctor d where (:departmentId is null or d.department.id = :departmentId) and (:keyword = '' or d.name like concat('%', :keyword, '%') or d.department.name like concat('%', :keyword, '%')) order by d.department.sortOrder asc, d.id asc")
    List<Doctor> search(@Param("departmentId") Long departmentId, @Param("keyword") String keyword);

    @EntityGraph(attributePaths = "department")
    Optional<Doctor> findOneById(Long id);

    long countByDepartmentId(Long departmentId);
}
