package edu.cju.pms.aop;

import edu.cju.pms.common.AuthContext;
import edu.cju.pms.entity.sys.OperationLog;
import edu.cju.pms.repository.OperationLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Aspect
@Component
public class OperationLogAspect {
    private final OperationLogRepository logRepo;

    public OperationLogAspect(OperationLogRepository logRepo) {
        this.logRepo = logRepo;
    }

    @AfterReturning("@annotation(logOp)")
    public void record(JoinPoint jp, LogOperation logOp) {
        try {
            OperationLog log = new OperationLog();
            log.setUsername(AuthContext.getCurrentUsername());
            log.setModule(logOp.module());
            log.setAction(logOp.action());
            String args = Arrays.toString(jp.getArgs());
            if (args.length() > 280) args = args.substring(0, 280) + "...";
            log.setTargetInfo(args);
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest req = attrs.getRequest();
                log.setIp(req.getRemoteAddr());
            }
            logRepo.save(log);
        } catch (Exception ignored) {
        }
    }
}
