package com.jarod.agentworkroom.utils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Type;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

public class SpringUtils {
	
	public static ServletRequestAttributes getRquestAttributes() {
		return (ServletRequestAttributes)RequestContextHolder.currentRequestAttributes();
	}
	
	public static HttpServletRequest getRequest() {
		HttpServletRequest request = getRquestAttributes().getRequest();
        return request;
	}
	
	public static <T extends Annotation> T getClassAnnotation(ProceedingJoinPoint proceedingJoinPoint, Class<T> annClass) throws Exception {
		return proceedingJoinPoint.getTarget().getClass().getAnnotation(annClass);
	}
	
	public static <T extends Annotation> T getMethodAnnotation(ProceedingJoinPoint proceedingJoinPoint, Class<T> annClass) throws Exception {
		return getMethod(proceedingJoinPoint).getAnnotation(annClass);
	}
	
	public static Method getMethod(ProceedingJoinPoint proceedingJoinPoint) throws Exception {
		MethodSignature method=(MethodSignature)proceedingJoinPoint.getSignature();
		Method realMethod = proceedingJoinPoint.getTarget().getClass().getDeclaredMethod(method.getName(), method.getParameterTypes());
		return realMethod;
	}
	
	public static Object[] getMethodParameters(ProceedingJoinPoint proceedingJoinPoint) {
		return proceedingJoinPoint.getArgs();
	}
	
	public static Type getMethodReturnType(ProceedingJoinPoint proceedingJoinPoint) throws Exception {
		return getMethod(proceedingJoinPoint).getGenericReturnType();
	}
}