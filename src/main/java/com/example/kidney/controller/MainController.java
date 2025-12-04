package com.example.kidney.controller;
import com.example.kidney.entity.DietPlan;
import com.example.kidney.entity.User;
import com.example.kidney.repository.DietPlanRepository;
import com.example.kidney.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.kidney.entity.DietTemplate;
import com.example.kidney.repository.DietTemplateRepository;
// 引入相关的类
import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import jakarta.servlet.http.HttpServletResponse; // 注意是 jakarta
import java.io.IOException;
import com.example.kidney.entity.DietRecord;
import com.example.kidney.repository.DietRecordRepository;
//import javax.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
public class MainController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DietPlanRepository dietPlanRepository;
    @Autowired
    private DietTemplateRepository dietTemplateRepository;
    // ✅ 注入新的 Repository
    @Autowired
    private DietRecordRepository dietRecordRepository;
    // --- 页面跳转 ---
    @GetMapping("/")
    public String index() { return "login"; }

    @GetMapping("/register")
    public String registerPage() { return "register"; }

    // ✅ 修改：登录接口 (增加验证码校验逻辑)
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam String code, // 👈 新增接收验证码
                        HttpSession session,
                        Model model) {

        // --- 1. 先校验验证码 ---
        String sessionCode = (String) session.getAttribute("CAPTCHA_KEY");
        // 校验完毕后最好移除 Session 中的验证码，防止重复使用
        session.removeAttribute("CAPTCHA_KEY");

        if (code == null || sessionCode == null || !code.equalsIgnoreCase(sessionCode)) {
            model.addAttribute("msg", "❌ 验证码错误，请重新输入");
            return "login";
        }

        // --- 2. 再校验用户名和密码 (原有逻辑) ---
//        User user = userRepository.findByUsername(username);
        User user = userRepository.findByUsernameOrPhone(username, username);
        if (user != null && user.getPassword().equals(password)) {
            if (user.getStatus() == 0) {
                model.addAttribute("msg", "账号审核中...");
                return "login";
            }
            session.setAttribute("user", user);
            if ("ADMIN".equals(user.getRole())) return "redirect:/admin/dashboard";
            if ("DOCTOR".equals(user.getRole())) return "redirect:/doctor/dashboard";
            return "redirect:/patient/dashboard";
        }

        model.addAttribute("msg", "用户名/手机号或密码错误");
        return "login";

    }
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // --- 注册逻辑 ---
    @PostMapping("/register")
    public String register(User user, Model model) {
        // 简单重名检查
        if (userRepository.findByUsername(user.getUsername()) != null) {
            model.addAttribute("msg", "用户名已存在");
            return "register";
        }

        // 医生默认状态为0（待审核），患者默认1（通过）
        if ("DOCTOR".equals(user.getRole())) {
            user.setStatus(0);
            model.addAttribute("msg", "医生注册成功，请等待管理员审核");
        } else {
            user.setStatus(1);
            model.addAttribute("msg", "注册成功，请登录");
        }
        userRepository.save(user);
        return "login";
    }

    // --- 管理员：审核医生 ---
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        List<User> pendingDoctors = userRepository.findByRoleAndStatus("DOCTOR", 0);
        model.addAttribute("doctors", pendingDoctors);
        return "admin_dashboard";
    }

    @GetMapping("/admin/approve/{id}")
    public String approveDoctor(@PathVariable Long id) {
        User doc = userRepository.findById(id).orElse(null);
        if (doc != null) {
            doc.setStatus(1);
            userRepository.save(doc);
        }
        return "redirect:/admin/dashboard";
    }

    // --- 医生：查看患者与制定方案 ---
    @GetMapping("/doctor/dashboard")
    public String doctorDashboard(HttpSession session, Model model) {
        User doctor = (User) session.getAttribute("user");
        if (doctor == null) return "redirect:/";

        // 1. 获取患者列表 (带上次方案时间逻辑)
        List<User> patients = userRepository.findByRole("PATIENT");
        for (User p : patients) {
            DietPlan lastPlan = dietPlanRepository.findTopByPatientIdOrderByCreateTimeDesc(p.getId());
            if (lastPlan != null) {
                p.setLastPlanTime(lastPlan.getCreateTime());
            }
        }

        // 2. ✅ 获取所有保存的模板
        List<DietTemplate> templates = dietTemplateRepository.findAll();

        model.addAttribute("patients", patients);
        model.addAttribute("templates", templates); // 传给前端
        model.addAttribute("doctor", doctor);
        return "doctor_dashboard";
    }

    // ✅ 新增：保存当前填写的方案为新模板
    @PostMapping("/doctor/saveTemplate")
    public String saveTemplate(DietTemplate template) {
        // 保存模板
        dietTemplateRepository.save(template);
        return "redirect:/doctor/dashboard";
    }

    @PostMapping("/doctor/addPlan")
    public String addPlan(DietPlan plan, HttpSession session) {
        User doctor = (User) session.getAttribute("user");
        plan.setDoctorId(doctor.getId());
        dietPlanRepository.save(plan);
        return "redirect:/doctor/dashboard";
    }

    // --- 患者：查看自己的方案 ---
    @GetMapping("/patient/dashboard")
    public String patientDashboard(HttpSession session, Model model) {
        User patient = (User) session.getAttribute("user");
        if (patient == null) return "redirect:/";

        // A. 获取医生开的方案 (原有逻辑保持不变)
        List<DietPlan> plans = dietPlanRepository.findByPatientId(patient.getId());
        plans.forEach(p -> {
            userRepository.findById(p.getDoctorId()).ifPresent(d -> p.setDoctorName(d.getRealName()));
        });

        // B. ✅ 获取患者的实际饮食记录 (新逻辑)
        List<DietRecord> records = dietRecordRepository.findByPatientIdOrderByRecordDateDesc(patient.getId());

        model.addAttribute("patient", patient);
        model.addAttribute("plans", plans);
        model.addAttribute("records", records); // 把记录传给前端

        return "patient_dashboard";
    }

    // ----------------------------------------------------
    // 2. 新增：处理患者提交的饮食记录
    // ----------------------------------------------------
    @PostMapping("/patient/addRecord")
    public String addRecord(DietRecord record, HttpSession session) {
        User patient = (User) session.getAttribute("user");
        if (patient == null) return "redirect:/";

        // 绑定当前登录的患者ID
        record.setPatientId(patient.getId());

        // 保存到数据库
        dietRecordRepository.save(record);

        // 保存完跳回主页，刷新显示
        return "redirect:/patient/dashboard";
    }

    // ✅ 新增：医生查看指定患者的饮食记录详情页
    @GetMapping("/doctor/patient/{id}/records")
    public String viewPatientRecords(@PathVariable("id") Long patientId, Model model, HttpSession session) {
        // 安全检查：确保当前登录的是医生
        User doctor = (User) session.getAttribute("user");
        if (doctor == null || !"DOCTOR".equals(doctor.getRole())) {
            return "redirect:/";
        }

        // 1. 查询患者信息 (用于在页面顶部显示 "正在查看 张三 的记录")
        User patient = userRepository.findById(patientId).orElse(null);
        if (patient == null) {
            return "redirect:/doctor/dashboard";
        }

        // 2. 查询该患者的所有饮食记录 (按时间倒序)
        List<DietRecord> records = dietRecordRepository.findByPatientIdOrderByRecordDateDesc(patientId);

        model.addAttribute("patient", patient);
        model.addAttribute("records", records);

        // 跳转到新的详情页面
        return "doctor_patient_records";
    }

    // ✅ 新增：医生修改患者信息的接口
    @PostMapping("/doctor/updatePatient")
    public String updatePatientInfo(User userForm, HttpSession session) {
        User doctor = (User) session.getAttribute("user");
        if (doctor == null || !"DOCTOR".equals(doctor.getRole())) {
            return "redirect:/";
        }

        User existingPatient = userRepository.findById(userForm.getId()).orElse(null);

        if (existingPatient != null) {
            // 1. 基本信息
            existingPatient.setRealName(userForm.getRealName());
            existingPatient.setAge(userForm.getAge());
            existingPatient.setIllnessType(userForm.getIllnessType());
            existingPatient.setIllnessStage(userForm.getIllnessStage());

            // 2. 联系方式与地址信息

            // ✅ 核心修改：如果手机号是空字符串，强制设为 null，否则会触发唯一索引报错
            if (userForm.getPhone() != null && userForm.getPhone().trim().isEmpty()) {
                existingPatient.setPhone(null);
            } else {
                existingPatient.setPhone(userForm.getPhone());
            }

            // 地址信息 (地址不用唯一，存空字符串没问题，也可以转null，看心情)
            existingPatient.setProvince(userForm.getProvince());
            existingPatient.setCity(userForm.getCity());
            existingPatient.setDistrict(userForm.getDistrict());
            existingPatient.setDetailAddress(userForm.getDetailAddress());

            userRepository.save(existingPatient);
        }

        return "redirect:/doctor/dashboard";
    }
    // ✅ 新增：生成验证码图片的接口
    @GetMapping("/captcha")
    public void getCaptcha(HttpServletResponse response, HttpSession session) throws IOException {
        // 定义图形验证码的长、宽、字符数、干扰线数量
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 20);

        // 1. 将验证码的文字（如 "AB12"）存入 Session，用于后续校验
        session.setAttribute("CAPTCHA_KEY", lineCaptcha.getCode());

        // 2. 将图片输出给浏览器
        response.setContentType("image/png");
        lineCaptcha.write(response.getOutputStream());
    }


}