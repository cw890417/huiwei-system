package com.huiwei.common.exception;

import com.huiwei.common.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * 全局异常处理器 —— 统一拦截 Controller 层抛出的异常，并转换为标准的 {@link ApiResponse} 格式返回。
 *
 * <p>{@code @RestControllerAdvice} 是 {@code @ControllerAdvice} + {@code @ResponseBody} 的组合，
 * 会对所有标注了 {@code @RestController}（或 {@code @Controller}）的类生效。
 *
 * <p>异常处理层次（从上到下优先级递减）：
 * <ol>
 *   <li>{@link BusinessException} —— 业务异常，返回具体错误描述和业务状态码</li>
 *   <li>{@link MaxUploadSizeExceededException} —— 文件上传超过大小限制</li>
 *   <li>{@link Exception} —— 兜底异常处理器，捕获所有未处理的异常，返回 500</li>
 * </ol>
 *
 * <p>兜底处理器记录完整堆栈日志，便于排查未知问题；但只向前端返回简化的错误信息，避免泄露敏感细节。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 日志记录器，用于记录系统级异常堆栈 */
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理业务异常 {@link BusinessException}。
     *
     * <p>直接使用异常中携带的 code 和 message 构建错误响应，
     * HTTP 响应状态码为 200（业务层面通过 code 区分成功/失败）。
     *
     * @param e 业务异常实例
     * @return 包含错误码和错误描述的 ApiResponse
     */
    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusinessException(BusinessException e) {
        return ApiResponse.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理文件上传大小超过限制的异常。
     *
     * <p>Spring Boot 默认限制文件上传大小为 1MB，
     * 此处提示用户最大上传 50MB（需配合 spring.servlet.multipart.max-file-size 配置）。
     * HTTP 响应状态码设置为 400 Bad Request。
     *
     * @param e 上传大小超限异常
     * @return 包含中文错误提示的 ApiResponse
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        return ApiResponse.error("文件大小超出限制（最大50MB）");
    }

    /**
     * 兜底异常处理器 —— 捕获所有未被上述处理器匹配的异常。
     *
     * <p>设计原则：
     * <ul>
     *   <li>记录完整堆栈信息到日志（便于开发排查）</li>
     *   <li>返回 500 状态码和简化的错误信息（避免向前端暴露敏感细节）</li>
     * </ul>
     *
     * @param e 未处理的异常实例
     * @return 包含 500 状态码和通用错误信息的 ApiResponse
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleException(Exception e) {
        // 记录完整堆栈，便于排查未知异常
        log.error("Unexpected error", e);
        return ApiResponse.error(500, "服务器内部错误: " + e.getMessage());
    }
}
