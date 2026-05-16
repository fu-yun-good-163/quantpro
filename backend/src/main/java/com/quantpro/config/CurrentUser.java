package com.quantpro.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记控制器方法参数：由 {@link CurrentUserArgumentResolver} 注入当前登录用户（来自 {@link JwtAuthFilter}）。
 * <p>注解本身无成员属性，仅作参数标记。
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface CurrentUser {
}
