package com.example.kidney.repository;

import com.example.kidney.entity.DietTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DietTemplateRepository extends JpaRepository<DietTemplate, Long> {
    // 可以扩展根据病种查询模板的方法
    // List<DietTemplate> findByIllnessType(String illnessType);
}