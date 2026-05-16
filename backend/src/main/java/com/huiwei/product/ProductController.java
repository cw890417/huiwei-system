package com.huiwei.product;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.huiwei.common.dto.ApiResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 商品管理 REST API 控制器。
 * <p>
 * 提供商品和商品分类两套 REST 接口，路径前缀统一为 <code>/api/v1</code>：
 * </p>
 *
 * <h3>商品接口（/api/v1/products）：</h3>
 * <ul>
 *   <li>列表分页查询（支持名称搜索和分类筛选）</li>
 *   <li>单个查询、新增、更新、删除</li>
 *   <li>Excel 批量导入</li>
 * </ul>
 *
 * <h3>分类接口（/api/v1/categories）：</h3>
 * <ul>
 *   <li>全量列表查询</li>
 *   <li>新增、更新、删除</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1")
public class ProductController {

    private final ProductService productService;

    /**
     * 构造器注入 ProductService。
     *
     * @param productService 商品业务服务
     */
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // ================================================================
    // 商品接口
    // ================================================================

    /**
     * 分页查询商品列表。
     * <p>
     * GET /api/v1/products?page=1&size=20&keyword=白菜&categoryId=1
     * </p>
     *
     * @param page       页码，默认 1
     * @param size       每页条数，默认 20
     * @param keyword    搜索关键词，模糊匹配商品名称（可选）
     * @param categoryId 分类 ID 筛选（可选）
     * @return 标准 API 响应，data 为分页结果
     */
    @GetMapping("/products")
    public ApiResponse<IPage<Product>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        return ApiResponse.success(productService.page(page, size, keyword, categoryId));
    }

    /**
     * 导出商品信息为 Excel 文件并下载。
     * <p>
     * GET /api/v1/products/export?keyword=白菜&categoryId=1
     * 注意：此方法必须在 {@code @GetMapping("/products/{id}")} 之前定义，
     * 否则 Spring MVC 会将 "export" 误解析为 {id} 路径变量。
     * </p>
     *
     * @param keyword    搜索关键词过滤（可选）
     * @param categoryId 分类 ID 过滤（可选）
     * @return ResponseEntity 包含 Excel 文件的字节数组
     */
    @GetMapping("/products/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        byte[] data = productService.exportToExcel(keyword, categoryId);
        String filename = URLEncoder.encode("商品信息.xlsx", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    /**
     * 按 ID 查询单个商品。
     * <p>
     * GET /api/v1/products/{id}
     * </p>
     *
     * @param id 商品主键 ID（路径变量）
     * @return 标准 API 响应，data 为商品实体
     */
    @GetMapping("/products/{id}")
    public ApiResponse<Product> get(@PathVariable Long id) {
        return ApiResponse.success(productService.getById(id));
    }

    /**
     * 新增商品。
     * <p>
     * POST /api/v1/products
     * 请求体为 JSON 格式的商品信息。
     * </p>
     *
     * @param product 商品实体（请求体 JSON）
     * @return 标准 API 响应，data 为插入后的商品实体（含自增 ID）
     */
    @PostMapping("/products")
    public ApiResponse<Product> create(@RequestBody Product product) {
        return ApiResponse.success(productService.create(product));
    }

    /**
     * 更新商品信息。
     * <p>
     * PUT /api/v1/products/{id}
     * 请求体为 JSON 格式，仅传需要更新的字段即可。
     * </p>
     *
     * @param id      商品主键 ID（路径变量）
     * @param product 包含更新字段的商品实体（请求体 JSON）
     * @return 标准 API 响应，data 为更新后的商品实体
     */
    @PutMapping("/products/{id}")
    public ApiResponse<Product> update(@PathVariable Long id, @RequestBody Product product) {
        return ApiResponse.success(productService.update(id, product));
    }

    /**
     * 删除商品。
     * <p>
     * DELETE /api/v1/products/{id}
     * </p>
     *
     * @param id 商品主键 ID（路径变量）
     * @return 标准 API 响应，无 data 内容
     */
    @DeleteMapping("/products/batch")
    public ApiResponse<Integer> deleteBatch(@RequestBody Map<String, List<Long>> body) {
        List<Long> ids = body.get("ids");
        return ApiResponse.success(productService.batchDelete(ids));
    }

    @DeleteMapping("/products/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ApiResponse.success();
    }

    /**
     * 从 Excel 文件批量导入商品。
     * <p>
     * POST /api/v1/products/import
     * 请求格式为 multipart/form-data，字段名必须为 "file"。
     * 注意：商品导入不会做去重处理，每次导入都是新增。
     * </p>
     *
     * @param file 上传的 Excel 文件（.xlsx 格式）
     * @return 标准 API 响应，data 为成功导入的记录条数
     */
    @PostMapping("/products/import")
    public ApiResponse<Integer> importProducts(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(productService.importFromExcel(file));
    }

    // ================================================================
    // 分类接口
    // ================================================================

    /**
     * 查询所有商品分类。
     * <p>
     * GET /api/v1/categories
     * 返回全量分类列表（不分页），按排序字段升序排列。
     * </p>
     *
     * @return 标准 API 响应，data 为全部分类列表
     */
    @GetMapping("/categories")
    public ApiResponse<List<Category>> listCategories() {
        return ApiResponse.success(productService.listCategories());
    }

    /**
     * 新增商品分类。
     * <p>
     * POST /api/v1/categories
     * 请求体为 JSON 格式的分类信息。
     * </p>
     *
     * @param category 分类实体（请求体 JSON）
     * @return 标准 API 响应，data 为插入后的分类实体（含自增 ID）
     */
    @PostMapping("/categories")
    public ApiResponse<Category> createCategory(@RequestBody Category category) {
        return ApiResponse.success(productService.createCategory(category));
    }

    /**
     * 更新商品分类。
     * <p>
     * PUT /api/v1/categories/{id}
     * </p>
     *
     * @param id       分类主键 ID（路径变量）
     * @param category 包含更新字段的分类实体（请求体 JSON）
     * @return 标准 API 响应，data 为更新后的分类实体
     */
    @PutMapping("/categories/{id}")
    public ApiResponse<Category> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        return ApiResponse.success(productService.updateCategory(id, category));
    }

    /**
     * 删除商品分类。
     * <p>
     * DELETE /api/v1/categories/{id}
     * </p>
     *
     * @param id 分类主键 ID（路径变量）
     * @return 标准 API 响应，无 data 内容
     */
    @DeleteMapping("/categories/{id}")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        productService.deleteCategory(id);
        return ApiResponse.success();
    }
}
