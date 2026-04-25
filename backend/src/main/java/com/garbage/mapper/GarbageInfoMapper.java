package com.garbage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.garbage.entity.GarbageInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GarbageInfoMapper extends BaseMapper<GarbageInfo> {
}
