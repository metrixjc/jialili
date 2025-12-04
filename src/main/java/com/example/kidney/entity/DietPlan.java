package com.example.kidney.entity;

import lombok.Data;
// 修改下面这一行：将 javax 改为 jakarta
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "diet_plans")
public class DietPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long patientId;
    private Long doctorId;
    private String breakfast;
    private String lunch;
    private String dinner;
    private String advice;

    @Column(name = "create_time")
    private LocalDateTime createTime = LocalDateTime.now();

    @Transient
    private String patientName;
    @Transient
    private String doctorName;
}