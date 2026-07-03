package com.familymeeting.web.mapper;

import com.familymeeting.web.domain.FmChildProfile;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 孩子资料Mapper (fm_child_profiles)
 *
 * @author familymeeting
 */
@Mapper
public interface FmChildProfileMapper {

    @Select("SELECT id, user_id, name, age, gender, avatar, created_at, updated_at FROM fm_child_profiles WHERE user_id = #{userId} ORDER BY created_at ASC")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    List<FmChildProfile> findByUserId(@Param("userId") Long userId);

    @Select("SELECT id, user_id, name, age, gender, avatar, created_at, updated_at FROM fm_child_profiles WHERE id = #{id}")
    @Results({
        @Result(column = "user_id", property = "userId"),
        @Result(column = "created_at", property = "createdAt"),
        @Result(column = "updated_at", property = "updatedAt")
    })
    FmChildProfile findById(@Param("id") Long id);

    @Insert("INSERT INTO fm_child_profiles (user_id, name, age, gender, avatar) VALUES (#{userId}, #{name}, #{age}, #{gender}, #{avatar})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FmChildProfile profile);

    @Update("UPDATE fm_child_profiles SET name = #{name}, age = #{age}, gender = #{gender}, avatar = #{avatar} WHERE id = #{id}")
    int update(FmChildProfile profile);

    @Delete("DELETE FROM fm_child_profiles WHERE id = #{id}")
    int delete(@Param("id") Long id);

    @Delete("DELETE FROM fm_child_profiles WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
