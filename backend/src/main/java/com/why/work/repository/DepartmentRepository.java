package com.why.work.repository;

import com.why.work.entity.Department;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    @Query("select d from Department d where (:keyword = '' or d.name like concat('%', :keyword, '%')) order by d.sortOrder asc, d.id asc")
    List<Department> search(@Param("keyword") String keyword);
}
