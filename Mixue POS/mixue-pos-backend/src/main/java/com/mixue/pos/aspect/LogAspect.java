package com.mixue.pos.aspect;

import com.mixue.pos.annotation.OperateLog;
import com.mixue.pos.entity.SysLog;
import com.mixue.pos.mapper.SysLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * 操作日志切面
 */
@Slf4j
@Aspect
@Component
public class LogAspect {
    
    @Autowired(required = false)
    private SysLogMapper sysLogMapper;
    
    @Around("@annotation(operateLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperateLog operateLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        // 执行目标方法
        Object result = joinPoint.proceed();
        
        long executeTime = System.currentTimeMillis() - startTime;
        
        // 异步保存日志
        saveLogAsync(joinPoint, operateLog, executeTime);
        
        return result;
    }
    
    private void saveLogAsync(ProceedingJoinPoint joinPoint, OperateLog operateLog, long executeTime) {
        try {
            SysLog sysLog = new SysLog();
            
            // 获取请求信息
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                sysLog.setIp(request.getRemoteAddr());
            }
            
            // 设置操作信息
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            sysLog.setOperation(operateLog.module() + "-" + operateLog.operation());
            sysLog.setStatus(1); // 成功
            
            // TODO: 异步保存到数据库
            // if (sysLogMapper != null) {
            //     sysLogMapper.insert(sysLog);
            // }
            
            log.info("操作日志: {} | IP: {} | 耗时: {}ms", 
                    sysLog.getOperation(), sysLog.getIp(), executeTime);
        } catch (Exception e) {
            log.error("保存操作日志失败", e);
        }
    }
}
