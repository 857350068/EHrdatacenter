package com.hr.datacenter.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ModelMapper {
    @Select("select id, model_code as modelCode, model_name as modelName, version_no as versionNo, status from hr_warning_model where deleted = 0 order by id desc limit #{offset}, #{size}")
    List<Map<String, Object>> page(@Param("offset") int offset, @Param("size") int size);

    @Select("select count(1) from hr_warning_model where deleted = 0")
    long count();

    @Update("update hr_warning_model set status = case when model_code = #{modelCode} and version_no = #{versionNo} then 'ACTIVE' else 'INACTIVE' end, updated_at = now() where model_code = #{modelCode} and deleted = 0")
    int activate(@Param("modelCode") String modelCode, @Param("versionNo") String versionNo);
}
