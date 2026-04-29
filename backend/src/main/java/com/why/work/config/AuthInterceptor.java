package com.why.work.config;

import com.why.work.entity.UserAccount;
import com.why.work.exception.BusinessException;
import com.why.work.repository.UserAccountRepository;
import java.util.Optional;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final UserAccountRepository userAccountRepository;

    public AuthInterceptor(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException(401, "请先登录后再操作");
        }

        String token = authorization.substring("Bearer ".length()).trim();
        Optional<UserAccount> optionalUser = userAccountRepository.findByAuthToken(token);
        if (!optionalUser.isPresent()) {
            throw new BusinessException(401, "登录状态已失效，请重新登录");
        }

        AuthContext.setCurrentUser(optionalUser.get());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }
}
