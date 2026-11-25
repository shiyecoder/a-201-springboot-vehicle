package com.vehicle.aspect;

import com.vehicle.annotation.OperLog;
import com.vehicle.service.SysLogService;
import com.vehicle.utils.JwtUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

/**
 * 操作日志AOP切面
 * 拦截所有标注了 @OperLog 注解的方法，自动记录操作日志
 */
@Aspect
@Component
public class OperLogAspect {

    @Autowired
    private SysLogService sysLogService;

    @Autowired
    private JwtUtils jwtUtils;

    @Pointcut("@annotation(com.vehicle.annotation.OperLog)")
    public void logPointCut() {}

    @AfterReturning("logPointCut()")
    public void doAfterReturning(JoinPoint joinPoint) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            OperLog operLog = method.getAnnotation(OperLog.class);
            if (operLog == null) {
                return;
            }

            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }
            HttpServletRequest request = attributes.getRequest();

            String operator = getOperator(request);
            String ip = getIpAddress(request);

            sysLogService.recordLog(operator, operLog.module(), operLog.type(), operLog.desc(), ip);
        } catch (Exception e) {
            // 日志记录失败不影响主业务
        }
    }

    private String getOperator(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            try {
                String token = bearerToken.substring(7);
                return jwtUtils.getUsernameFromToken(token);
            } catch (Exception e) {
                return "未知用户";
            }
        }
        return "未知用户";
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
