package com.library.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/password")
    public Map<String, Object> testPassword(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        
        String plainPassword = request.get("password");
        String hashFromDB = request.get("hash");
        
        // 生成新的哈希
        String newHash = passwordEncoder.encode(plainPassword);
        
        // 验证密码
        boolean matches = passwordEncoder.matches(plainPassword, hashFromDB);
        
        result.put("plainPassword", plainPassword);
        result.put("hashFromDB", hashFromDB);
        result.put("newHash", newHash);
        result.put("matches", matches);
        result.put("hashLength", hashFromDB != null ? hashFromDB.length() : 0);
        result.put("validBCryptFormat", hashFromDB != null && (hashFromDB.startsWith("$2a$") || hashFromDB.startsWith("$2b$") || hashFromDB.startsWith("$2y$")));
        
        return result;
    }
}
