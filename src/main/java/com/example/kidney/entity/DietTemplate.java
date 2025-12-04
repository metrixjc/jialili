package com.example.kidney.entity;

import lombok.Data;
import jakarta.persistence.*;

@Data
@Entity
@Table(name = "diet_templates")
public class DietTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 模板名称，例如 "肾病综合征-幼儿期方案"
    private String name;

    // 对应病种（可选，用于分类）
    private String illnessType;

    @Column(columnDefinition = "TEXT")
    private String breakfast;

    @Column(columnDefinition = "TEXT")
    private String lunch;

    @Column(columnDefinition = "TEXT")
    private String dinner;

    @Column(columnDefinition = "TEXT")
    private String advice;
}