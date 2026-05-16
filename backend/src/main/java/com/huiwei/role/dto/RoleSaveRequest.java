package com.huiwei.role.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

/**
 * 角色保存请求 DTO —— 用于创建和更新角色，包含角色基本信息和模块权限列表。
 *
 * <p>权限列表格式：每个元素为 {@code "module:level"}，例如：
 * <ul>
 *   <li>{@code "inventory:rw"} —— 库存模块的读写权限</li>
 *   <li>{@code "products:r"} —— 商品模块的只读权限</li>
 * </ul>
 * 权限级别：{@code r}=只读，{@code rw}=读写
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleSaveRequest {

    /** 角色名称，必填 */
    @NotBlank(message = "角色名称不能为空")
    private String name;

    /** 角色描述，可选 */
    private String description;

    /**
     * 模块权限列表，每个元素格式为 "module:level"。
     * 如 ["inventory:rw", "products:r"]。
     * 可以为空（无任何模块权限），也可以完全省略。
     */
    private List<String> permissions;
}
