package com.huiwei.common.security;

import java.util.HashMap;
import java.util.Map;

/**
 * 权限模块枚举 —— 定义系统支持的所有功能模块及其与URL路径的映射关系。
 *
 * <p>每个枚举值对应一个业务模块，{@link #resolveModule(String)} 方法
 * 根据请求URI路径解析出对应的模块名称，供权限拦截器使用。
 *
 * <p>模块列表：
 * <ul>
 *   <li>DASHBOARD —— 仪表盘</li>
 *   <li>INVENTORY —— 库存管理</li>
 *   <li>LEADERS —— 团长管理</li>
 *   <li>ORDERS —— 订单管理</li>
 *   <li>PRODUCTS —— 商品管理</li>
 *   <li>PACKING —— 打包管理</li>
 *   <li>SHIPPING —— 发货管理</li>
 *   <li>FINANCE —— 财务管理</li>
 *   <li>HISTORY —— 历史记录</li>
 *   <li>AFTERSALES —— 售后服务</li>
 *   <li>DICT —— 数据字典</li>
 * </ul>
 */
public enum PermissionModule {
    DASHBOARD("dashboard"), INVENTORY("inventory"), LEADERS("leaders"),
    ORDERS("orders"), PRODUCTS("products"), PACKING("packing"),
    SHIPPING("shipping"), FINANCE("finance"), HISTORY("history"),
    AFTERSALES("aftersales"), DICT("dict");

    /** 模块名称 */
    private final String module;
    PermissionModule(String module) { this.module = module; }
    public String getModule() { return module; }

    /** URL路径前缀到模块名称的映射表 */
    private static final Map<String, String> PATH_MODULE_MAP = new HashMap<>();
    static {
        PATH_MODULE_MAP.put("/leaders", "leaders");
        PATH_MODULE_MAP.put("/products", "products");
        PATH_MODULE_MAP.put("/categories", "products");
        PATH_MODULE_MAP.put("/inventory", "inventory");
        PATH_MODULE_MAP.put("/orders", "orders");
        PATH_MODULE_MAP.put("/packing", "packing");
        PATH_MODULE_MAP.put("/shipping", "shipping");
        PATH_MODULE_MAP.put("/finance", "finance");
        PATH_MODULE_MAP.put("/history", "history");
        PATH_MODULE_MAP.put("/aftersales", "aftersales");
        PATH_MODULE_MAP.put("/dict", "dict");
        PATH_MODULE_MAP.put("/dashboard", "dashboard");
    }

    /**
     * 根据请求URI解析对应的模块名称。
     *
     * @param uri 请求URI路径
     * @return 对应的模块名称，未匹配到任何模块时返回 null
     */
    public static String resolveModule(String uri) {
        for (Map.Entry<String, String> entry : PATH_MODULE_MAP.entrySet()) {
            if (uri.contains(entry.getKey())) return entry.getValue();
        }
        return null;
    }
}
