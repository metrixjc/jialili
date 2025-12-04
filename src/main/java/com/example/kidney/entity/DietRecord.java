package com.example.kidney.entity;

import lombok.Data;
import jakarta.persistence.*; // Spring Boot 3 使用 jakarta
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "diet_records")
public class DietRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 关联患者的ID
    private Long patientId;

    // 记录日期 (例如: 2023-12-05)
    @Column(nullable = false)
    private LocalDate recordDate;

    // 实际摄入内容 - 使用 TEXT 类型存储长文本
    @Column(columnDefinition = "TEXT")
    private String breakfast;

    @Column(columnDefinition = "TEXT")
    private String lunch;

    @Column(columnDefinition = "TEXT")
    private String dinner;

    // 备注/反馈 (例如: "今天有点恶心，吃得少")
    @Column(columnDefinition = "TEXT")
    private String notes;

    // 记录创建/提交的时间
    private LocalDateTime createTime;

    // 在数据保存前自动填充时间
    @PrePersist
    public void prePersist() {
        if (this.createTime == null) {
            this.createTime = LocalDateTime.now();
        }
        // 如果前端没传日期，默认记录为今天
        if (this.recordDate == null) {
            this.recordDate = LocalDate.now();
        }
    }
}