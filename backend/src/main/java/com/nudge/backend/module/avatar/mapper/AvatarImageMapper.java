package com.nudge.backend.module.avatar.mapper;

import com.nudge.backend.module.avatar.entity.AvatarImage;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface AvatarImageMapper {

    @Select("SELECT * FROM avatar_images")
    List<AvatarImage> findAll();

    @Select("SELECT COUNT(*) FROM avatar_images")
    int countDefaults();

    @Select("SELECT * FROM avatar_images WHERE id = #{id}")
    AvatarImage findById(@Param("id") Long id);

    @Insert("INSERT INTO avatar_images (data_uri) VALUES (#{dataUri})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AvatarImage image);

    @Delete("DELETE FROM avatar_images WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
