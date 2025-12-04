
package com.example.kidney.repository;
import com.example.kidney.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
    List<User> findByRole(String role);
    List<User> findByRoleAndStatus(String role, Integer status);
    // ✅ 新增：同时查找用户名 OR 手机号
    User findByUsernameOrPhone(String username, String phone);
}
