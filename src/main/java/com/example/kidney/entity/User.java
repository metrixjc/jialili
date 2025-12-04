package com.example.kidney.entity;
import lombok.Data;
import jakarta.persistence.*; // 保持使用 jakarta
import java.time.LocalDateTime; // ✅ 记得导入这个
@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String role;
    private Integer status;
    private Integer age;
    @Transient
    private LocalDateTime lastPlanTime;

    // ✅ 新增字段：病种
    private String illnessType;

    // 原有字段：用于存 "1期", "2期" 等
    private String illnessStage;

    // ✅ 新增字段
    private String phone;          // 手机号
    private String province;       // 省
    private String city;           // 市
    private String district;       // 区/县
    private String detailAddress;  // 详细街道地址
}