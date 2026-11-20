package com.jarod.agentworkroom.aop;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.jarod.agentworkroom.annotation.ResponseRaw;
import com.jarod.agentworkroom.bean.Response;
import com.jarod.agentworkroom.utils.SpringUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Aspect
@Component
@Order(100)
public class ControllerAop {
	
	public boolean isRaw(ProceedingJoinPoint proceedingJoinPoint) throws Exception {
		return isAnn(proceedingJoinPoint,ResponseRaw.class);
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public boolean isAnn(ProceedingJoinPoint proceedingJoinPoint, Class annClass) throws Exception {
		return SpringUtils.getClassAnnotation(proceedingJoinPoint, annClass)!=null 
				||
				SpringUtils.getMethodAnnotation(proceedingJoinPoint, annClass)!=null;
	}
	
	public <T extends Annotation> T getMethodAnn(ProceedingJoinPoint proceedingJoinPoint, Class<T> annClass) throws Exception {
		MethodSignature method=(MethodSignature)proceedingJoinPoint.getSignature();
		Method realMethod = proceedingJoinPoint.getTarget().getClass().getDeclaredMethod(method.getName(), method.getParameterTypes());
		return realMethod.getAnnotation(annClass);
	}
	
	@Pointcut("execution(public * com.jarod.agentworkroom.controller..*.*(..))")
    public void controllers() {
    }
	
	@Around(value = "controllers()")
    public Object doAroundAdvice(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
		Response response=new Response();
		try {
			Object obj = proceedingJoinPoint.proceed(proceedingJoinPoint.getArgs());
			response.setData(obj);
		} catch(Throwable t) {
			log.error("controller execute error",t);
			response.setCode(500);
			response.setMsg(t.getMessage());
		}
				
		if (this.isRaw(proceedingJoinPoint) ) {
			return response.getData();
		} else {
			return response;
		}
	}
	
}