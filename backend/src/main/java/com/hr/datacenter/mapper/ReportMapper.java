package com.hr.datacenter.mapper;

import com.hr.datacenter.domain.entity.ReportInstance;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ReportMapper {
    @Insert("insert into hr_report_instance(template_id, report_name, period_start, period_end, file_url, status, trigger_type, generated_by, generated_at, created_at) " +
            "values(#{templateId}, #{reportName}, #{periodStart}, #{periodEnd}, #{fileUrl}, #{status}, 'MANUAL', 1, #{generatedAt}, now())")
    int insert(ReportInstance instance);

    @Select("select id, template_id, report_name, period_start, period_end, file_url, status, generated_at, retry_count, error_message from hr_report_instance order by id desc limit #{offset}, #{size}")
    List<ReportInstance> page(@Param("offset") int offset, @Param("size") int size);

    @Select("select count(1) from hr_report_instance")
    long count();

    @Select("select id, template_id, report_name, period_start, period_end, file_url, status, generated_at, retry_count, error_message from hr_report_instance where id = #{id} limit 1")
    ReportInstance findById(Long id);

    @Update("update hr_report_instance set status = 'SUCCESS', file_url = #{fileUrl}, error_message = null, retry_count = retry_count + 1, generated_at = now(), updated_at = now() where id = #{id}")
    int retrySuccess(@Param("id") Long id, @Param("fileUrl") String fileUrl);
}
