package com.hr.datacenter.service;

import com.hr.datacenter.common.BizException;
import com.hr.datacenter.domain.dto.LoginRequest;
import com.hr.datacenter.domain.dto.RegisterRequest;
import com.hr.datacenter.domain.entity.SysUser;
import com.hr.datacenter.mapper.SysUserMapper;
import com.hr.datacenter.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AuthService {
    private final SysUserMapper sysUserMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthService(SysUserMapper sysUserMapper, JwtTokenProvider jwtTokenProvider, PasswordEncoder passwordEncoder) {
        this.sysUserMapper = sysUserMapper;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    public Map<String, Object> login(LoginRequest request) {
        SysUser user = sysUserMapper.findByUsername(request.getUsername());
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(40101, "账号不存在或已禁用");
        }
        boolean passwordPassed;
        if (user.getPasswordHash() != null && user.getPasswordHash().startsWith("$2")) {
            passwordPassed = passwordEncoder.matches(request.getPassword(), user.getPasswordHash());
        } else {
            passwordPassed = request.getPassword().equals(user.getPasswordHash());
        }
        if (!passwordPassed) {
            throw new BizException(40101, "用户名或密码错误");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("accessToken", jwtTokenProvider.generateAccessToken(user.getId(), user.getUsername(), user.getDataScope()));
        data.put("refreshToken", jwtTokenProvider.generateRefreshToken(user.getId(), user.getUsername()));
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("dataScope", user.getDataScope());
        return data;
    }

    public Map<String, Object> refreshToken(String refreshToken) {
        Claims claims = jwtTokenProvider.parseClaims(refreshToken);
        if (!"refresh".equals(claims.get("tokenType", String.class))) {
            throw new BizException(40101, "无效刷新令牌");
        }
        Long userId = claims.get("uid", Long.class);
        SysUser user = sysUserMapper.findById(userId);
        if (user == null) {
            throw new BizException(40101, "用户不存在");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("accessToken", jwtTokenProvider.generateAccessToken(user.getId(), user.getUsername(), user.getDataScope()));
        data.put("refreshToken", refreshToken);
        return data;
    }

    public Map<String, Object> register(RegisterRequest request) {
        SysUser existed = sysUserMapper.findByUsername(request.getUsername());
        if (existed != null) {
            throw new BizException(40001, "用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setMobile(request.getMobile());
        user.setEmail(request.getEmail());
        user.setDeptId(request.getDeptId() == null ? 1L : request.getDeptId());
        sysUserMapper.insert(user);
        SysUser created = sysUserMapper.findByUsername(request.getUsername());
        if (created != null) {
            sysUserMapper.insertUserRole(created.getId(), 3L);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("username", request.getUsername());
        data.put("status", "REGISTERED");
        return data;
    }
}
