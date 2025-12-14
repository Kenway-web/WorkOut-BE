package com.workoutapp.common.api;

import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;

import java.lang.reflect.Method;
import java.util.Set;

public class VersionedRequestMappingHandlerMapping extends RequestMappingHandlerMapping {

    @Override
    protected boolean isHandler(Class<?> beanType) {
        return AnnotatedElementUtils.hasAnnotation(beanType, ApiVersion.class) || super.isHandler(beanType);
    }

    @Override
    protected RequestMappingInfo getMappingForMethod(Method method, Class<?> handlerType) {
        RequestMappingInfo info = super.getMappingForMethod(method, handlerType);
        if (info == null) {
            return null;
        }

        ApiVersion apiVersion = AnnotatedElementUtils.findMergedAnnotation(method, ApiVersion.class);
        if (apiVersion == null) {
            apiVersion = AnnotatedElementUtils.findMergedAnnotation(handlerType, ApiVersion.class);
        }

        if (apiVersion != null) {
            Set<String> paths = info.getPathPatternsCondition().getPatterns();
            RequestMappingInfo.Builder builder = RequestMappingInfo.paths();
            
            for (String version : apiVersion.value()) {
                for (String path : paths) {
                    String versionedPath = "/api/" + version + path;
                    builder.path(versionedPath);
                }
            }
            
            return builder
                    .methods(info.getMethodsCondition().getMethods())
                    .params(info.getParamsCondition())
                    .headers(info.getHeadersCondition())
                    .consumes(info.getConsumesCondition())
                    .produces(info.getProducesCondition())
                    .build()
                    .combine(info);
        }

        return info;
    }
}

