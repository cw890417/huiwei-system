package com.huiwei.dict;

import com.huiwei.common.dto.ApiResponse;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 系统字典 REST API 控制器。
 * <p>
 * 提供字典（码值）的查询、CRUD、批量删除、Excel 导入导出接口。
 * 路径前缀为 <code>/api/v1/dict</code>。
 * </p>
 */
@RestController
@RequestMapping("/api/v1/dict")
public class SysDictController {

    private final SysDictService sysDictService;

    public SysDictController(SysDictService sysDictService) {
        this.sysDictService = sysDictService;
    }

    /**
     * 按类型查询启用的字典项（供前端下拉框等组件使用）。
     */
    @GetMapping("/list")
    public ApiResponse<List<SysDict>> listByType(@RequestParam String type) {
        return ApiResponse.success(sysDictService.listByType(type));
    }

    /**
     * 查询所有字典项（管理页面用）。
     */
    @GetMapping
    public ApiResponse<List<SysDict>> listAll() {
        return ApiResponse.success(sysDictService.listAll());
    }

    /**
     * 按 ID 查询单个字典项。
     */
    @GetMapping("/{id}")
    public ApiResponse<SysDict> get(@PathVariable Long id) {
        return ApiResponse.success(sysDictService.getById(id));
    }

    /**
     * 新增字典项。
     */
    @PostMapping
    public ApiResponse<SysDict> create(@RequestBody SysDict dict) {
        return ApiResponse.success(sysDictService.create(dict));
    }

    /**
     * 更新字典项。
     */
    @PutMapping("/{id}")
    public ApiResponse<SysDict> update(@PathVariable Long id, @RequestBody SysDict dict) {
        return ApiResponse.success(sysDictService.update(id, dict));
    }

    /**
     * 删除单个字典项。
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        sysDictService.delete(id);
        return ApiResponse.success();
    }

    /**
     * 批量删除字典项。
     * <p>
     * DELETE /api/v1/dict/batch
     * 请求体：{"ids": [1, 2, 3]}
     * </p>
     */
    @DeleteMapping("/batch")
    public ApiResponse<Integer> batchDelete(@RequestBody Map<String, List<Long>> body) {
        List<Long> ids = body.get("ids");
        return ApiResponse.success(sysDictService.batchDelete(ids));
    }

    /**
     * 从 Excel 文件批量导入字典项。
     * <p>
     * POST /api/v1/dict/import
     * 请求格式：multipart/form-data，字段名 "file"
     * </p>
     */
    @PostMapping("/import")
    public ApiResponse<String> importDicts(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(sysDictService.importFromExcel(file));
    }

    /**
     * 导出所有字典项为 Excel 文件并触发浏览器下载。
     * <p>
     * GET /api/v1/dict/export
     * 返回 .xlsx 格式的二进制流，Content-Disposition 指定中文文件名。
     * </p>
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportDicts() {
        byte[] bytes = sysDictService.exportToExcel();
        String filename = URLEncoder.encode("码值信息.xlsx", StandardCharsets.UTF_8)
                .replace("+", "%20");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(filename, StandardCharsets.UTF_8).build());
        return ResponseEntity.ok().headers(headers).body(bytes);
    }
}
