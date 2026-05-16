package com.huiwei.leader;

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
 * 团长管理 REST API 控制器。
 * <p>
 * 提供团长资源的 HTTP 接口，包括：
 * </p>
 * <ul>
 *   <li>列表分页查询（支持关键词搜索和配送方式筛选）</li>
 *   <li>单个查询、新增、更新、删除（标准 CRUD）</li>
 *   <li>Excel 批量导入</li>
 *   <li>Excel 导出下载</li>
 * </ul>
 *
 * <p>所有接口路径前缀为 <code>/api/v1/leaders</code>。</p>
 */
@RestController
@RequestMapping("/api/v1/leaders")
public class LeaderController {

    private final LeaderService leaderService;

    /**
     * 构造器注入 LeaderService。
     *
     * @param leaderService 团长业务服务
     */
    public LeaderController(LeaderService leaderService) {
        this.leaderService = leaderService;
    }

    /**
     * 分页查询团长列表。
     * <p>
     * GET /api/v1/leaders?page=1&size=20&keyword=张三&deliveryType=送货上门
     * </p>
     *
     * @param page         页码，默认 1
     * @param size         每页条数，默认 20
     * @param keyword      搜索关键词，模糊匹配团长姓名（可选）
     * @param deliveryType 配送方式筛选（可选）
     * @return 标准 API 响应，data 为分页结果
     */
    @GetMapping
    public ApiResponse<IPage<Leader>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String deliveryType) {
        return ApiResponse.success(leaderService.page(page, size, keyword, deliveryType));
    }

    /**
     * 导出团长信息为 Excel 文件并下载。
     * <p>
     * GET /api/v1/leaders/export?keyword=张三&deliveryType=送货上门
     * 注意：必须在 {@code @GetMapping("/{id}")} 之前定义，避免路由冲突。
     * </p>
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String deliveryType) {
        byte[] data = leaderService.exportToExcel(keyword, deliveryType);
        String filename = URLEncoder.encode("团长信息.xlsx", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    /**
     * 按 ID 查询单个团长。
     * <p>
     * GET /api/v1/leaders/{id}
     * </p>
     *
     * @param id 团长主键 ID（路径变量）
     * @return 标准 API 响应，data 为团长实体
     */
    @GetMapping("/{id}")
    public ApiResponse<Leader> get(@PathVariable Long id) {
        return ApiResponse.success(leaderService.getById(id));
    }

    /**
     * 新增团长。
     * <p>
     * POST /api/v1/leaders
     * 请求体为 JSON 格式的团长信息，ID 字段不传（由数据库自增生成）。
     * </p>
     *
     * @param leader 团长实体（请求体 JSON）
     * @return 标准 API 响应，data 为插入后的团长实体（含自增 ID）
     */
    @PostMapping
    public ApiResponse<Leader> create(@RequestBody Leader leader) {
        return ApiResponse.success(leaderService.create(leader));
    }

    /**
     * 更新团长信息。
     * <p>
     * PUT /api/v1/leaders/{id}
     * 请求体为 JSON 格式的团长信息，仅传需要更新的字段即可。
     * </p>
     *
     * @param id     团长主键 ID（路径变量）
     * @param leader 包含更新字段的团长实体（请求体 JSON）
     * @return 标准 API 响应，data 为更新后的团长实体
     */
    @PutMapping("/{id}")
    public ApiResponse<Leader> update(@PathVariable Long id, @RequestBody Leader leader) {
        return ApiResponse.success(leaderService.update(id, leader));
    }

    /**
     * 删除团长。
     * <p>
     * DELETE /api/v1/leaders/{id}
     * </p>
     *
     * @param id 团长主键 ID（路径变量）
     * @return 标准 API 响应，无 data 内容
     */
    @DeleteMapping("/batch")
    public ApiResponse<Integer> deleteBatch(@RequestBody Map<String, List<Long>> body) {
        List<Long> ids = body.get("ids");
        return ApiResponse.success(leaderService.batchDelete(ids));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        leaderService.delete(id);
        return ApiResponse.success();
    }

    /**
     * 从 Excel 文件批量导入团长。
     * <p>
     * POST /api/v1/leaders/import
     * 请求格式为 multipart/form-data，字段名必须为 "file"。
     * 导入策略：按团长姓名去重，已存在则更新，不存在则新增。
     * </p>
     *
     * @param file 上传的 Excel 文件（.xlsx 格式）
     * @return 标准 API 响应，data 为成功导入的记录条数
     */
    @PostMapping("/import")
    public ApiResponse<Integer> importLeaders(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(leaderService.importFromExcel(file));
    }

}
