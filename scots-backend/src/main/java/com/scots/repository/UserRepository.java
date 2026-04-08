package com.scots.repository;

import com.scots.entity.User;
import com.scots.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<User> findByRole(Role role);

    Page<User> findByRole(Role role, Pageable pageable);

    List<User> findByDepartment(String department);

    Page<User> findByDepartment(String department, Pageable pageable);

    Page<User> findByDepartmentAndRole(String department, Role role, Pageable pageable);

    List<User> findByClassName(String className);

    Page<User> findByClassName(String className, Pageable pageable);

    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    long countByRole(@Param("role") Role role);

    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role AND u.department = :department")
    long countByRoleAndDepartment(@Param("role") Role role, @Param("department") String department);

    @Query("SELECT u FROM User u WHERE u.role = :role AND u.department = :department")
    Page<User> findByRoleAndDepartment(@Param("role") Role role, @Param("department") String department, Pageable pageable);

    @Query("SELECT u FROM User u WHERE " +
           "(LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<User> searchUsers(@Param("search") String search, Pageable pageable);
}
