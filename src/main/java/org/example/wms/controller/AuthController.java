package org.example.wms.controller;

import org.example.wms.common.JwtUtil;
import org.example.wms.common.Result;
import org.example.wms.dto.LoginRequest;
import org.example.wms.entity.SysUser;
import org.example.wms.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.annotation.PostConstruct;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @PostConstruct
    public void initializeDemoAccount() {
        String initial = System.getenv("WMS_INITIAL_ADMIN_PASSWORD");
        if (initial == null || initial.isBlank()) return;
        SysUser admin = sysUserService.getByUsername("admin");
        if (admin != null && "{uninitialized}".equals(admin.getPassword())) {
            if (initial.length() < 12 || initial.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
                throw new IllegalArgumentException("Choose at least 12 characters and at most 72 UTF-8 bytes");
            }
            SysUser patch = new SysUser();
            patch.setUserId(admin.getUserId());
            patch.setPassword(passwordEncoder.encode(initial));
            sysUserService.update(patch);
        }
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
        try {
            // 验证用户
            SysUser user = sysUserService.getByUsername(loginRequest.getUsername());
            if (user == null) {
                return Result.error("用户名不存在");
            }

            // 验证密码
            boolean passwordMatch = passwordEncoder.matches(loginRequest.getPassword(), user.getPassword());
            if (!passwordMatch) {
                return Result.error("密码错误");
            }

            // 生成JWT令牌
            String token = jwtUtil.generateToken(user.getUserId().toString());

            // 构建响应数据
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            user.setPassword(null);
            response.put("user", user);

            return Result.success("登录成功", response);
        } catch (Exception e) {
            logger.error("Login error: " + e.getMessage(), e);
            return Result.error("登录失败: " + e.getMessage());
        }
    }

    @GetMapping("/me")
    public Result<SysUser> me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof SysUser)) {
            return Result.error(401, "未登录或登录已过期");
        }
        SysUser user = (SysUser) authentication.getPrincipal();
        user.setPassword(null);
        return Result.success(user);
    }
}
