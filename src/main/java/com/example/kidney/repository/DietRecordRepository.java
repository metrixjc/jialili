package com.example.kidney.repository;

import com.example.kidney.entity.DietRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DietRecordRepository extends JpaRepository<DietRecord, Long> {

    // ✅ 查询指定患者的记录，并按记录日期降序排列 (最新的在前面)
    List<DietRecord> findByPatientIdOrderByRecordDateDesc(Long patientId);
}