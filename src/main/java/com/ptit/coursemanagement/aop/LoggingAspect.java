package com.ptit.coursemanagement.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

/**
 * AOP Logging Aspect: tách biệt logic ghi log khỏi code xử lý nghiệp vụ
 * Theo yêu cầu UC-04: Ghi log tự động khi chấm điểm
 * Sử dụng @AfterReturning và @AfterThrowing để log bất cứ khi nào có sự kiện quan trọng
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    /**
     * Log trước khi gọi method (pointcut)
     * Áp dụng cho tất cả controller
     */
    @Before("execution(* com.ptit.coursemanagement.controller..*.*(..))")
    public void logBefore(JoinPoint joinPoint) {
        log.debug(" Gọi API: {} | Tham số: {}",
                joinPoint.getSignature().getName(),
                joinPoint.getArgs());
    }

    /**
     * Log sau khi method thực hiện thành công (xử lý chấm điểm)
     * Áp dụng cho GradeService.gradeSubmission()
     */
    @AfterReturning(pointcut = "execution(* com.ptit.coursemanagement.service.GradeService.gradeSubmission(..))", 
                    returning = "result")
    public void logAfterGrading(JoinPoint joinPoint, Object result) {
        log.info(" CHẤM ĐIỂM THÀNH CÔNG | Method: {} | Result: {}",
                joinPoint.getSignature().getName(),
                result);
    }

    /**
     * Log khi có exception xảy ra
     * Áp dụng cho tất cả service
     */
    @AfterThrowing(pointcut = "execution(* com.ptit.coursemanagement.service..*.*(..))", 
                   throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable ex) {
        log.error(" LỖI: {} | Exception: {}",
                joinPoint.getSignature().getName(),
                ex.getMessage(),
                ex);
    }

    /**
     * Log chi tiết cho các hoạt động quan trọng (Authentication)
     */
    @AfterReturning(pointcut = "execution(* com.ptit.coursemanagement.service.AuthService.login(..))", 
                    returning = "result")
    public void logAuthentication(JoinPoint joinPoint, Object result) {
        log.info(" ĐĂNG NHẬP | User đã xác thực thành công");
    }

    /**
     * Log khi logout (thu hồi token)
     */
    @AfterReturning(pointcut = "execution(* com.ptit.coursemanagement.service.AuthService.logout(..))")
    public void logLogout(JoinPoint joinPoint) {
        log.info(" ĐĂNG XUẤT | Token đã được thu hồi");
    }

    /**
     * Log khi sinh viên nộp bài
     */
    @AfterReturning(pointcut = "execution(* com.ptit.coursemanagement.service.SubmissionService.submitAssignment(..))", 
                    returning = "result")
    public void logSubmission(JoinPoint joinPoint, Object result) {
        log.info(" NỘP BÀI | Bài nộp đã được lưu thành công");
    }

    /**
     * Log khi upload tài liệu
     */
    @AfterReturning(pointcut = "execution(* com.ptit.coursemanagement.service.MaterialService.uploadMaterial(..))", 
                    returning = "result")
    public void logMaterialUpload(JoinPoint joinPoint, Object result) {
        log.info(" UPLOAD TÀI LIỆU | Tài liệu bài giảng đã được tải lên thành công");
    }
}
