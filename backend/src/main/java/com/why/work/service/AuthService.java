package com.why.work.service;

import com.why.work.config.AuthContext;
import com.why.work.dto.AuthRequest;
import com.why.work.dto.RegisterRequest;
import com.why.work.entity.AccountType;
import com.why.work.entity.UserAccount;
import com.why.work.entity.UserRole;
import com.why.work.exception.BusinessException;
import com.why.work.repository.UserAccountRepository;
import com.why.work.util.HashUtils;
import com.why.work.util.TokenUtils;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final UserAccountRepository userAccountRepository;

    public AuthService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional
    public Map<String, Object> register(RegisterRequest request) {
        AccountType accountType = parseAccountType(request.getAccountType());
        String account = request.getAccount().trim();
        validateAccount(accountType, account);
        if (userAccountRepository.findByAccount(account).isPresent()) {
            throw new BusinessException("该账号已注册");
        }

        UserAccount user = new UserAccount();
        user.setAccountType(accountType);
        user.setAccount(account);
        user.setPasswordHash(HashUtils.sha256(request.getPassword()));
        user.setRole(UserRole.PATIENT);
        user.setLastLoginAt(LocalDateTime.now());
        user.setAuthToken(TokenUtils.nextToken());
        userAccountRepository.save(user);
        return buildAuthPayload(user);
    }

    @Transactional
    public Map<String, Object> login(AuthRequest request) {
        UserAccount user = userAccountRepository.findByAccount(request.getAccount().trim())
                .orElseThrow(() -> new BusinessException("账号或密码错误"));
        if (!HashUtils.sha256(request.getPassword()).equals(user.getPasswordHash())) {
            throw new BusinessException("账号或密码错误");
        }

        user.setAuthToken(TokenUtils.nextToken());
        user.setLastLoginAt(LocalDateTime.now());
        userAccountRepository.save(user);
        return buildAuthPayload(user);
    }

    public Map<String, Object> currentUser() {
        UserAccount user = requireCurrentUser();
        return buildUserPayload(user);
    }

    private UserAccount requireCurrentUser() {
        UserAccount user = AuthContext.getCurrentUser();
        if (user == null) {
            throw new BusinessException(401, "请先登录");
        }
        return user;
    }

    private AccountType parseAccountType(String accountType) {
        try {
            return AccountType.valueOf(accountType.trim().toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new BusinessException("账号类型仅支持 PHONE 或 EMAIL");
        }
    }

    private void validateAccount(AccountType accountType, String account) {
        boolean valid = accountType == AccountType.PHONE
                ? PHONE_PATTERN.matcher(account).matches()
                : EMAIL_PATTERN.matcher(account).matches();
        if (!valid) {
            throw new BusinessException(accountType == AccountType.PHONE ? "手机号格式不正确" : "邮箱格式不正确");
        }
    }

    private Map<String, Object> buildAuthPayload(UserAccount user) {
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("token", user.getAuthToken());
        payload.put("user", buildUserPayload(user));
        return payload;
    }

    private Map<String, Object> buildUserPayload(UserAccount user) {
        Map<String, Object> userMap = new LinkedHashMap<String, Object>();
        userMap.put("id", user.getId());
        userMap.put("account", user.getAccount());
        userMap.put("accountType", user.getAccountType());
        userMap.put("role", user.getRole());
        userMap.put("lastLoginAt", user.getLastLoginAt());
        return userMap;
    }
}
