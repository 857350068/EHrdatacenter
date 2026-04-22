package com.hr.datacenter.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface SyncTaskMapper {
    @Insert("insert into hr_sync_task(task_code, task_name, task_type, source_table, target_table, sync_mode, status, last_success_time, next_run_time, created_at, updated_at) " +
            "values(#{taskCode}, #{taskName}, #{taskType}, #{sourceTable}, #{targetTable}, #{syncMode}, #{status}, now(), date_add(now(), interval 1 hour), now(), now())")
    int insertTask(@Param("taskCode") String taskCode,
                   @Param("taskName") String taskName,
                   @Param("taskType") String taskType,
                   @Param("sourceTable") String sourceTable,
                   @Param("targetTable") String targetTable,
                   @Param("syncMode") String syncMode,
                   @Param("status") String status);

    @Update("update hr_sync_task set status = #{status}, error_message = #{errorMessage}, updated_at = now() where task_code = #{taskCode}")
    int updateTask(@Param("taskCode") String taskCode, @Param("status") String status, @Param("errorMessage") String errorMessage);

    @Select("select id, task_code as taskCode, task_name as taskName, task_type as taskType, source_table as sourceTable, target_table as targetTable, sync_mode as syncMode, status, updated_at as updatedAt " +
            "from hr_sync_task where deleted = 0 order by id desc limit #{offset}, #{size}")
    List<Map<String, Object>> page(@Param("offset") int offset, @Param("size") int size);

    @Select("select count(1) from hr_sync_task where deleted = 0")
    long count();
}
