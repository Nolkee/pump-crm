package edu.cju.pms.controller;

import edu.cju.pms.aop.LogOperation;
import edu.cju.pms.common.AuthContext;
import edu.cju.pms.common.Result;
import edu.cju.pms.entity.sys.OperationLog;
import edu.cju.pms.repository.OperationLogRepository;
import edu.cju.pms.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService authService;
    private final OperationLogRepository logRepo;

    public AuthController(AuthService authService, OperationLogRepository logRepo) {
        this.authService = authService;
        this.logRepo = logRepo;
    }

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        return Result.ok(Map.of(
                "status", "UP",
                "service", "PumpMarketingServiceSystem",
                "version", "1.0.0"
        ));
    }

    @PostMapping("/auth/login")
    @LogOperation(module = "系统认证", action = "用户登录")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        return Result.ok(authService.login(body.get("username"), body.get("password")));
    }

    @PostMapping("/auth/logout")
    public Result<Void> logout(@RequestHeader(value = "X-Auth-Token", required = false) String token) {
        authService.logout(token);
        return Result.ok();
    }

    @GetMapping("/auth/me")
    public Result<Map<String, Object>> me() {
        return Result.ok(authService.sanitizeUser(AuthContext.get()));
    }

    @GetMapping("/sys/logs")
    public Result<List<OperationLog>> logs() {
        return Result.ok(logRepo.findTop100ByOrderByCreatedAtDesc());
    }
}
