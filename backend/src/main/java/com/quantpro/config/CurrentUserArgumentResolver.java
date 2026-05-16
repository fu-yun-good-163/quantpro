package com.quantpro.config;

import com.quantpro.entity.User;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * 将 {@link #ATTR} 中的 {@link com.quantpro.entity.User} 绑定到带 {@link CurrentUser} 注解的方法参数。
 */
@Component
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    /** {@link JwtAuthFilter} 写入的 request 属性名。 */
    public static final String ATTR = "currentUser";

    /** 仅处理带 {@link CurrentUser} 且类型为 {@link User}（或其子类）的参数。 */
    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUser.class)
                && User.class.isAssignableFrom(parameter.getParameterType());
    }

    /** 从 request 作用域取出已由过滤器放入的 {@link User}。 */
    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory) {
        return webRequest.getAttribute(ATTR, NativeWebRequest.SCOPE_REQUEST);
    }
}
