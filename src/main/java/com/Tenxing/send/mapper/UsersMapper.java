package com.Tenxing.send.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.Tenxing.send.entity.UsersEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;



@Mapper
public interface UsersMapper extends BaseMapper<UsersEntity> {

    @Select("<script>" +
            "SELECT COUNT(1) FROM students " +
            "WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach> " +
            "AND is_deleted = 0" +
            "</script>")
    int countByIds(@Param("ids") List<Long> ids);

    // 批量更新（注解写SQL）
    @Update("<script>" +
            "UPDATE students SET teachers_name = #{teacherName} " +
            "WHERE id IN " +
            "<foreach collection='studentIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach> " +
            "AND is_deleted = 0" +
            "</script>")
    int batchUpdateTeacher(
            @Param("studentIds") List<Long> studentIds,
            @Param("teacherName") String teacherName
    );

}
