package com.raju.learning.aop;

import lombok.extern.slf4j.Slf4j;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

// formatter:off

/**
 * The Class MethodLoggingAspect.
 */
@Aspect
@Component
@Slf4j
public class MethodLoggingAspect {

  /**
   * Application package point cut.
   */
  // Targets all classes and all methods inside your base package
  @Pointcut("execution(* com.raju.learning..*(..)) " +
      "&& !within(com.raju.learning.config..*) " +
      "&& !within(com.raju.learning.aop..*)")
  public void applicationPackagePointCut() {
  }

  /**
   * Log execution time and trace.
   *
   * @param joinPoint the join point
   * @return the object
   * @throws Throwable the throwable
   */
  @Around("applicationPackagePointCut()")
  public Object logExecutionTimeAndTrace(ProceedingJoinPoint joinPoint) throws Throwable {
    // Get class and method names
    String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
    String methodName = joinPoint.getSignature().getName();

    // Start Time
    StopWatch stopWatch = new StopWatch();
    stopWatch.start();

    log.info("START: {}.{}", className, methodName);

    try {
      Object result = joinPoint.proceed();

      stopWatch.stop();
      long timeMillis = stopWatch.getTotalTimeMillis();

      log.info("{}: {}.{} | Time: {} ms", (timeMillis > 1000 ? "SLOW" : "END"), className, methodName, timeMillis);

      return result;
    } catch (Throwable ex) {
      stopWatch.stop();
      log.error("ERROR: {}.{} | Time: {} ms | msg: {}",
          className, methodName, stopWatch.getTotalTimeMillis(), ex.getMessage());
      throw ex;
    }
  }

}

//formatter:on
