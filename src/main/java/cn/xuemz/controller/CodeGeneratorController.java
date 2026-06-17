package cn.xuemz.controller;

import cn.xuemz.constants.Constants;
import cn.xuemz.generator.bean.ColumnData;
import cn.xuemz.pojo.dto.CodegenGenerateDto;
import cn.xuemz.pojo.dto.FindSysCodegenLogPageDto;
import cn.xuemz.pojo.dto.ListTablesDto;
import cn.xuemz.pojo.entity.SysCodegenLogDo;
import cn.xuemz.pojo.vo.CodegenFileCheckVo;
import cn.xuemz.pojo.vo.CodegenResultVo;
import cn.xuemz.pojo.vo.TableInfoVo;
import cn.xuemz.result.ReturnData;
import cn.xuemz.service.CodeGeneratorService;
import cn.xuemz.service.SysCodegenLogService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.annotation.Resource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 代码生成器控制器
 *
 * @author xue_mz
 */
@RestController
@RequestMapping("codeGenerator")
@ConditionalOnProperty(prefix = "xuemz.codegen", name = "enabled", havingValue = "true", matchIfMissing = true)
public class CodeGeneratorController {

    @Resource
    private CodeGeneratorService codeGeneratorService;

    @Resource
    private SysCodegenLogService sysCodegenLogService;

    /**
     * 查询数据库表列表
     */
    @PostMapping("/listTables")
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "')")
    public ReturnData<List<TableInfoVo>> listTables(@RequestBody(required = false) ListTablesDto dto) throws Exception {
        return ReturnData.ok(codeGeneratorService.listTables(dto));
    }

    /**
     * 查询表字段信息
     */
    @PostMapping("/getTableColumns")
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "')")
    public ReturnData<List<ColumnData>> getTableColumns(@RequestParam("tableName") String tableName) throws Exception {
        return ReturnData.ok(codeGeneratorService.getTableColumns(tableName));
    }

    /**
     * 检测待生成文件是否已存在
     */
    @PostMapping("/checkFiles")
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "')")
    public ReturnData<List<CodegenFileCheckVo>> checkFiles(@RequestBody CodegenGenerateDto dto) {
        return ReturnData.ok(codeGeneratorService.checkFiles(dto));
    }

    /**
     * 执行代码生成
     */
    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "')")
    public ReturnData<List<CodegenResultVo>> generate(@RequestBody CodegenGenerateDto dto) {
        return ReturnData.ok(codeGeneratorService.generate(dto));
    }

    /**
     * 分页查询代码生成操作记录
     */
    @PostMapping("/findCodegenLogPage")
    @PreAuthorize("hasAnyRole('" + Constants.SUPER_ADMIN_IDENTIFY + "')")
    public ReturnData<IPage<SysCodegenLogDo>> findCodegenLogPage(@RequestBody FindSysCodegenLogPageDto dto) {
        return ReturnData.ok(sysCodegenLogService.findCodegenLogPage(dto));
    }
}
