package com.quantpro.api;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 与前端约定的统一 JSON 结构：{@code code=0} 表示成功，非 0 为业务错误码；{@code data} 为载荷。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /** 业务状态码，0 表示成功。 */
    private int code;
    /** 人类可读提示或错误说明。 */
    private String message;
    /** 成功时的数据体；失败时多为 {@code null}。 */
    private T data;

    /** 成功响应，默认提示语 {@code ok}。 */
    public static <T> ApiResponse<T> ok(T data) {
        return ok(data, "ok");
    }

    /** 成功响应并自定义 {@code message}。 */
    public static <T> ApiResponse<T> ok(T data, String message) {
        ApiResponse<T> r = new ApiResponse<>();
        r.code = 0;
        r.message = message;
        r.data = data;
        return r;
    }

    /** 业务失败：{@code data} 置空，HTTP 状态码由控制器/过滤器另行决定。 */
    public static <T> ApiResponse<T> fail(int code, String message) {
        ApiResponse<T> r = new ApiResponse<>();
        r.code = code;
        r.message = message;
        r.data = null;
        return r;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
