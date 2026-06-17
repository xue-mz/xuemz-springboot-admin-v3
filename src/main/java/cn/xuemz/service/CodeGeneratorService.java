package cn.xuemz.service;

import cn.hutool.core.util.StrUtil;
import cn.xuemz.generator.bean.ColumnData;
import cn.xuemz.generator.gen.*;
import cn.xuemz.generator.utils.CodegenPathUtil;
import cn.xuemz.generator.utils.CreateBeanUtil;
import cn.xuemz.pojo.dto.CodegenGenerateDto;
import cn.xuemz.pojo.dto.ListTablesDto;
import cn.xuemz.pojo.entity.SysCodegenLogDo;
import cn.xuemz.pojo.entity.SysUserDo;
import cn.xuemz.pojo.vo.CodegenFileCheckVo;
import cn.xuemz.pojo.vo.CodegenResultVo;
import cn.xuemz.pojo.vo.TableInfoVo;
import cn.xuemz.security.SecurityUtils;
import cn.xuemz.utils.DataVerifyUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 代码生成业务服务
 *
 * @author xue_mz
 */
@Service
public class CodeGeneratorService {

    private static final List<String> DEFAULT_GEN_TYPES = Arrays.asList(
            "entity", "controller", "service", "mapper", "pageDto"
    );

    @Value("${xuemz.codegen.output-path:${user.dir}/src/main/java/cn/xuemz/}")
    private String outputPath;

    @Resource
    private CreateBeanUtil createBeanUtil;

    @Resource
    private SysCodegenLogService sysCodegenLogService;

    @Resource
    private ObjectMapper objectMapper;

    private final GenerateEntity generateEntity = new GenerateEntity();
    private final GenerateController generateController = new GenerateController();
    private final GenerateService generateService = new GenerateService();
    private final GenerateMapper generateMapper = new GenerateMapper();
    private final GeneratePageDto generatePageDto = new GeneratePageDto();

    /**
     * 查询数据库表列表
     */
    public List<TableInfoVo> listTables(ListTablesDto dto) throws Exception {
        String prefix = dto == null ? null : dto.getTablePrefix();
        return createBeanUtil.listTables(prefix);
    }

    /**
     * 查询表字段信息
     */
    public List<ColumnData> getTableColumns(String tableName) throws Exception {
        DataVerifyUtils.objIsBlankError(tableName);
        return createBeanUtil.getColumnDatas(tableName);
    }

    /**
     * 检测待生成文件是否已存在
     */
    public List<CodegenFileCheckVo> checkFiles(CodegenGenerateDto dto) {
        DataVerifyUtils.objIsBlankError(dto.getTableNames(), dto.getAuthor());
        Set<String> genTypeSet = resolveGenTypes(dto.getGenTypes());
        String pckPath = normalizeOutputPath(outputPath);
        List<CodegenFileCheckVo> checkList = new ArrayList<>();

        for (String tableName : dto.getTableNames()) {
            for (String genType : genTypeSet) {
                File targetFile = CodegenPathUtil.resolveTargetFile(pckPath, tableName, genType);
                CodegenFileCheckVo checkVo = new CodegenFileCheckVo();
                checkVo.setTableName(tableName);
                checkVo.setGenType(genType);
                checkVo.setFilePath(targetFile.getAbsolutePath());
                checkVo.setExists(targetFile.exists());
                checkList.add(checkVo);
            }
        }
        return checkList;
    }

    /**
     * 执行代码生成
     */
    public List<CodegenResultVo> generate(CodegenGenerateDto dto) {
        DataVerifyUtils.objIsBlankError(dto.getTableNames(), dto.getAuthor());
        Set<String> genTypeSet = resolveGenTypes(dto.getGenTypes());
        boolean overwrite = Boolean.TRUE.equals(dto.getOverwrite());
        String pckPath = normalizeOutputPath(outputPath);
        List<CodegenResultVo> results = new ArrayList<>();

        for (int i = 0; i < dto.getTableNames().size(); i++) {
            String tableName = dto.getTableNames().get(i);
            String tableComment = resolveTableComment(dto, i);
            CodegenResultVo resultVo = new CodegenResultVo();
            resultVo.setTableName(tableName);
            List<String> genFiles = new ArrayList<>();
            try {
                if (genTypeSet.contains("entity")) {
                    genFiles.add(generateEntity.genEntity(tableName, pckPath, dto.getAuthor(), tableComment, createBeanUtil, overwrite));
                }
                if (genTypeSet.contains("controller")) {
                    genFiles.add(generateController.genController(tableName, pckPath, dto.getAuthor(), tableComment, overwrite));
                }
                if (genTypeSet.contains("service")) {
                    genFiles.add(generateService.genService(tableName, pckPath, dto.getAuthor(), tableComment, overwrite));
                }
                if (genTypeSet.contains("mapper")) {
                    genFiles.add(generateMapper.genMapper(tableName, pckPath, dto.getAuthor(), tableComment, overwrite));
                }
                if (genTypeSet.contains("pageDto")) {
                    genFiles.add(generatePageDto.genGeneratePageDto(tableName, pckPath, dto.getAuthor(), tableComment, overwrite));
                }
                resultVo.setStatus(1);
                resultVo.setGenFiles(genFiles);
                saveCodegenLog(tableName, tableComment, dto.getAuthor(), genTypeSet, genFiles, 1, null);
            } catch (Exception e) {
                resultVo.setStatus(0);
                resultVo.setGenFiles(genFiles);
                resultVo.setErrorMsg(e.getMessage());
                saveCodegenLog(tableName, tableComment, dto.getAuthor(), genTypeSet, genFiles, 0, e.getMessage());
            }
            results.add(resultVo);
        }
        return results;
    }

    private Set<String> resolveGenTypes(List<String> genTypes) {
        if (genTypes == null || genTypes.isEmpty()) {
            return new HashSet<>(DEFAULT_GEN_TYPES);
        }
        return new HashSet<>(genTypes);
    }

    private String resolveTableComment(CodegenGenerateDto dto, int index) {
        if (dto.getTableComments() != null && dto.getTableComments().size() > index) {
            return StrUtil.blankToDefault(dto.getTableComments().get(index), dto.getTableNames().get(index));
        }
        return dto.getTableNames().get(index);
    }

    private void saveCodegenLog(String tableName,
                                String tableComment,
                                String author,
                                Set<String> genTypeSet,
                                List<String> genFiles,
                                int status,
                                String errorMsg) {
        SysCodegenLogDo logDo = new SysCodegenLogDo();
        logDo.setTableName(tableName);
        logDo.setTableComment(tableComment);
        logDo.setAuthor(author);
        logDo.setGenTypes(String.join(",", genTypeSet));
        logDo.setGenFiles(toJson(genFiles));
        logDo.setStatus(status);
        logDo.setErrorMsg(errorMsg);
        SysUserDo currentUser = SecurityUtils.getCurrentUser();
        if (currentUser != null) {
            logDo.setOperatorAccount(currentUser.getAccount());
            logDo.setOperatorName(currentUser.getUserName());
        }
        sysCodegenLogService.save(logDo);
    }

    private String toJson(List<String> genFiles) {
        try {
            return objectMapper.writeValueAsString(genFiles);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }

    private String normalizeOutputPath(String path) {
        return CodegenPathUtil.normalizeOutputPath(path);
    }
}
