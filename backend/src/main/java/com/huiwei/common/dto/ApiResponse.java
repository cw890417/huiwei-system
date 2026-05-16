package com.huiwei.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 统一 API 响应包装类 —— 所有 Controller 接口使用此类封装返回结果，
 * 确保前端收到统一格式的 JSON 响应。
 *
 * <p>响应结构：
 * <pre>{@code
 * {
 *   "code": 200,        // 业务状态码：200 成功，400 客户端错误，500 服务端错误
 *   "message": "success", // 提示信息
 *   "data": { ... }     // 业务数据（泛型）
 * }
 * }</pre>
 *
 * <p>提供静态工厂方法，简化 Controller 层的响应构建：
 * <ul>
 *   <li>{@link #success(Object)} —— 成功响应，带数据</li>
 *   <li>{@link #error(String)} —— 错误响应，默认状态码 400</li>
 *   <li>{@link #error(int, String)} —— 错误响应，自定义状态码</li>
 *   <li>{@link #page(List, long, int, int)} —— 分页响应，数据包装在 {@link PageData} 中</li>
 * </ul>
 *
 * @param <T> 响应数据的类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    /** 业务状态码：200 成功，400 客户端错误，500 服务端错误 */
    private int code;

    /** 响应携带的业务数据 */
    private T data;

    /** 提示信息：成功时为 "success"，失败时为具体错误描述 */
    private String message;

    /**
     * 构建成功响应（带数据）。
     *
     * @param <T>  数据类型
     * @param data 响应数据
     * @return 状态码 200、message 为 "success" 的成功响应
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(200, data, "success");
    }

    /**
     * 构建成功响应（无数据）。
     *
     * <p>用于不需要返回数据的接口（如删除操作）。
     *
     * @param <T> 数据类型
     * @return 状态码 200、data 为 null、message 为 "success" 的成功响应
     */
    public static <T> ApiResponse<T> success() {
        return new ApiResponse<>(200, null, "success");
    }

    /**
     * 构建错误响应（自定义状态码和消息）。
     *
     * @param <T>     数据类型
     * @param code    业务错误码
     * @param message 错误描述信息
     * @return 指定状态码的错误响应
     */
    public static <T> ApiResponse<T> error(int code, String message) {
        return new ApiResponse<>(code, null, message);
    }

    /**
     * 构建错误响应（默认状态码 400，Bad Request）。
     *
     * @param <T>     数据类型
     * @param message 错误描述信息
     * @return 状态码 400 的错误响应
     */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(400, null, message);
    }

    /**
     * 构建分页成功响应。
     *
     * <p>将分页相关字段（记录列表、总条数、页码、每页大小）封装到内嵌的 {@link PageData} 对象中，
     * 前端可以通过统一的格式解析分页数据。
     *
     * @param <T>     记录类型
     * @param records 当前页的记录列表
     * @param total   符合条件的总记录数
     * @param page    当前页码
     * @param size    每页大小
     * @return 状态码 200 的成功响应，data 为 {@link PageData} 对象
     */
    public static <T> ApiResponse<PageData<T>> page(List<T> records, long total, int page, int size) {
        return new ApiResponse<>(200, new PageData<>(records, total, page, size), "success");
    }

    /**
     * 分页数据内嵌类 —— 封装分页查询的返回结构。
     *
     * <p>包含字段：
     * <ul>
     *   <li>{@code records} —— 当前页的记录列表</li>
     *   <li>{@code total} —— 符合条件的总记录数（用于计算总页数）</li>
     *   <li>{@code page} —— 当前页码</li>
     *   <li>{@code size} —— 每页大小</li>
     * </ul>
     *
     * @param <T> 记录类型
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PageData<T> {
        /** 当前页的记录列表 */
        private List<T> records;
        /** 符合条件的总记录数 */
        private long total;
        /** 当前页码 */
        private int page;
        /** 每页大小 */
        private int size;
    }
}
