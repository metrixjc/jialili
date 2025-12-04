package com.example.kidney.repository;
import com.example.kidney.entity.DietPlan;
import com.example.kidney.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DietPlanRepository extends JpaRepository<DietPlan, Long> {
    List<DietPlan> findByPatientId(Long patientId);
    // ✅ 新增：根据患者ID查询，按时间倒序排列，只取第1条（即最新的一条）
    DietPlan findTopByPatientIdOrderByCreateTimeDesc(Long patientId);
}