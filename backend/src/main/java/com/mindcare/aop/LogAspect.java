package com.mindcare.aop;

import cn.hutool.core.util.StrUtil;
import com.mindcare.common.Result;
import com.mindcare.common.AppException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@Slf4j
public class LogAspect {

    @Around("execution(* com.mindcare.controller.*.*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();

        // 获取请求路径
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String uri = "";
        if (attrs != null) {
            uri = attrs.getRequest().getRequestURI();
        }

        log.info("→ [{}] {} args={}", uri, methodName, StrUtil.sub(joinPoint.getArgs().toString(), 0, 200));

        Object result = joinPoint.proceed();

        long duration = System.currentTimeMillis() - start;
        log.info("← [{}] {} cost={}ms", uri, methodName, duration);

        return result;
    }
}
