package edu.cju.pms.service;

import edu.cju.pms.common.BizException;
import edu.cju.pms.entity.sys.SysUser;
import edu.cju.pms.repository.SysUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {
    private final SysUserRepository userRepo;

    @Value("${app.token-ttl:43200000}")
    private long tokenTtl;

    private record SessionEntry(Long userId, long expireAt) {}
    private final Map<String, SessionEntry> tokenStore = new ConcurrentHashMap<>();

    public AuthService(SysUserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public static String sha256(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Map<String, Object> login(String username, String password) {
        SysUser user = userRepo.findByUsername(username)
                .orElseThrow(() -> new BizException(401, "用户名或密码错误"));
        if (!user.getPasswordHash().equals(sha256(password))) {
            throw new BizException(401, "用户名或密码错误");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new BizException(403, "该账号已被停用");
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenStore.put(token, new SessionEntry(user.getId(), System.currentTimeMillis() + tokenTtl));
        return Map.of(
                "token", token,
                "user", sanitizeUser(user)
        );
    }

    public SysUser validateToken(String token) {
        if (token == null || token.isBlank()) return null;
        SessionEntry entry = tokenStore.get(token);
        if (entry == null) return null;
        if (System.currentTimeMillis() > entry.expireAt()) {
            tokenStore.remove(token);
            return null;
        }
        return userRepo.findById(entry.userId()).orElse(null);
    }

    public void logout(String token) {
        if (token != null) tokenStore.remove(token);
    }

    public Map<String, Object> sanitizeUser(SysUser u) {
        return Map.of(
                "id", u.getId(),
                "username", u.getUsername(),
                "realName", u.getRealName(),
                "role", u.getRole(),
                "department", u.getDepartment() == null ? "" : u.getDepartment(),
                "regionId", u.getRegionId() == null ? 0L : u.getRegionId(),
                "regionName", u.getRegionName() == null ? "" : u.getRegionName(),
                "position", u.getPosition() == null ? "" : u.getPosition(),
                "phone", u.getPhone() == null ? "" : u.getPhone()
        );
    }
}
