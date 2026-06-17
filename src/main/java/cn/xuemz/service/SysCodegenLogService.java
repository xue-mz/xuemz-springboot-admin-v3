package cn.xuemz.service;

import cn.xuemz.mapper.SysCodegenLogMapper;
import cn.xuemz.pojo.dto.FindSysCodegenLogPageDto;
import cn.xuemz.pojo.entity.SysCodegenLogDo;
import cn.xuemz.utils.DataVerifyUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 代码生成操作记录业务服务
 *
 * @author xue_mz
 */
@Service
public class SysCodegenLogService extends ServiceImpl<SysCodegenLogMapper, SysCodegenLogDo> {

    /**
     * 分页查询代码生成操作记录
     */
    public IPage<SysCodegenLogDo> findCodegenLogPage(FindSysCodegenLogPageDto dto) {
        Page<SysCodegenLogDo> page = new Page<>(dto.getPageNo(), dto.getPageSize());
        LambdaQueryWrapper<SysCodegenLogDo> queryWrapper = new LambdaQueryWrapper<SysCodegenLogDo>()
                .like(DataVerifyUtils.objIsNotBlank(dto.getTableName()), SysCodegenLogDo::getTableName, dto.getTableName())
                .like(DataVerifyUtils.objIsNotBlank(dto.getOperatorAccount()), SysCodegenLogDo::getOperatorAccount, dto.getOperatorAccount())
                .orderByDesc(SysCodegenLogDo::getCreationTime);
        return page(page, queryWrapper);
    }
}
