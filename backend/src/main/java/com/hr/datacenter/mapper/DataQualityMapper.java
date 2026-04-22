package com.hr.datacenter.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface DataQualityMapper {
    @Insert("insert into hr_data_quality_task(task_code, stat_date, complete_rate, unique_rate, consistency_rate, timeliness_rate, issue_count, status, report_json, created_at) " +
            "values(#{taskCode}, #{statDate}, #{completeRate}, #{uniqueRate}, #{consistencyRate}, #{timelinessRate}, #{issueCount}, #{status}, #{reportJson}, now())")
    int insert(@Param("taskCode") String taskCode,
               @Param("statDate") String statDate,
               @Param("completeRate") double completeRate,
               @Param("uniqueRate") double uniqueRate,
               @Param("consistencyRate") double consistencyRate,
               @Param("timelinessRate") double timelinessRate,
               @Param("issueCount") int issueCount,
               @Param("status") String status,
               @Param("reportJson") String reportJson);

    @Select("select id, task_code as taskCode, stat_date as statDate, complete_rate as completeRate, unique_rate as uniqueRate, consistency_rate as consistencyRate, timeliness_rate as timelinessRate, issue_count as issueCount, status, created_at as createdAt " +
            "from hr_data_quality_task order by id desc limit #{offset}, #{size}")
    List<Map<String, Object>> page(@Param("offset") int offset, @Param("size") int size);

    @Select("select count(1) from hr_data_quality_task")
    long count();
}
