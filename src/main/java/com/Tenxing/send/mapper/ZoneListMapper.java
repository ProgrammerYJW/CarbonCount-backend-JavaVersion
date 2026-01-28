package com.Tenxing.send.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.Tenxing.send.entity.ZoneListEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.Map;

@Mapper
public interface ZoneListMapper extends BaseMapper<ZoneListEntity> {

    @Select("SELECT id, name, is_deleted FROM teachers WHERE id = #{id}")
    Map<String, Object> selectById(@Param("id") Long id);

}
