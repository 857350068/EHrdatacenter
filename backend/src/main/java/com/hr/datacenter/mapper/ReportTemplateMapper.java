package com.hr.datacenter.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ReportTemplateMapper {
    @Select("select id, template_code as templateCode, template_name as templateName, report_type as reportType, status from hr_report_template where deleted = 0 order by id desc limit #{offset}, #{size}")
    List<Map<String, Object>> page(@Param("offset") int offset, @Param("size") int size);

    @Select("select count(1) from hr_report_template where deleted = 0")
    long count();

    @Insert("insert into hr_report_template(template_code, template_name, report_type, config_json, status, created_by, updated_by, created_at, updated_at, deleted) " +
            "values(#{templateCode}, #{templateName}, #{reportType}, '{}', 1, 1, 1, now(), now(), 0)")
    int insert(@Param("templateCode") String templateCode, @Param("templateName") String templateName, @Param("reportType") String reportType);
}
