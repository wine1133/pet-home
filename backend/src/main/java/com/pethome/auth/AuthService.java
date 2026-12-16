package com.pethome.auth;

import com.pethome.common.BizException;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {
    private static final String SECRET = "pet-home-2026-secret-key-please-change-in-production";
    private static final long EXPIRE_MS = 7L * 24 * 3600 * 1000;

    public String createToken(Long id, String role, String username) {
        long exp = System.currentTimeMillis() + EXPIRE_MS;
        String payload = id + ":" + role + ":" + username + ":" + exp;
        String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        return encoded + "." + sign(encoded);
    }

    public Map<String, Object> parse(String token) {
        if (token == null || !token.contains(".")) throw new BizException(401, "请先登录");
        String[] parts = token.split("\\.");
        if (parts.length != 2 || !sign(parts[0]).equals(parts[1])) throw new BizException(401, "登录状态无效，请重新登录");
        String payload = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
        String[] vals = payload.split(":", 4);
        if (vals.length != 4) throw new BizException(401, "登录状态无效");
        long exp = Long.parseLong(vals[3]);
        if (exp < System.currentTimeMillis()) throw new BizException(401, "登录已过期，请重新登录");
        Map<String, Object> user = new HashMap<>();
        user.put("id", Long.parseLong(vals[0]));
        user.put("role", vals[1]);
        user.put("username", vals[2]);
        return user;
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
}
