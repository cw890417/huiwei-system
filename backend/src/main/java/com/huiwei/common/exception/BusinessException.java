package com.huiwei.common.exception;

import lombok.Getter;

/**
 * 业务异常类 —— 用于在 Service 层抛出可预见的业务逻辑错误。
 *
 * <p>与普通 {@link RuntimeException} 的区别：
 * <ul>
 *   <li>携带业务状态码（{@code code}），默认 400（Bad Request）</li>
 *   <li>由 {@link GlobalExceptionHandler} 统一捕获并转换为标准 API 响应</li>
 *   <li>避免在 Service 层直接返回错误码，保持代码整洁</li>
 * </ul>
 *
 * <p>使用示例：
 * <pre>{@code
 * throw new BusinessException("用户名或密码错误");
 * throw new BusinessException(403, "权限不足");
 * }</pre>
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 业务错误码 */
    private final int code;

    /**
     * 构造业务异常（默认状态码 400）。
     *
     * @param message 错误描述信息，会通过 {@link GlobalExceptionHandler} 返回给前端
     */
    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }

    /**
     * 构造业务异常（自定义状态码）。
     *
     * @param code    自定义 HTTP 业务错误码
     * @param message 错误描述信息
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
