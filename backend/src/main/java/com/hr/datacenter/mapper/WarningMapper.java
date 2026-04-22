package com.hr.datacenter.mapper;

import com.hr.datacenter.domain.entity.WarningRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface WarningMapper {
    @Select("<script>" +
            "select id, warning_type, employee_id, dept_id, risk_level, score, status, reason_json, created_at " +
            "from hr_warning_record where 1=1 " +
            "<if test='riskLevel != null and riskLevel != \"\"'> and risk_level = #{riskLevel}</if>" +
            "<if test='status != null and status != \"\"'> and status = #{status}</if>" +
            "order by id desc limit #{offset}, #{size}" +
            "</script>")
    List<WarningRecord> page(@Param("offset") int offset, @Param("size") int size, @Param("riskLevel") String riskLevel, @Param("status") String status);

    @Select("<script>" +
            "select count(1) from hr_warning_record where 1=1 " +
            "<if test='riskLevel != null and riskLevel != \"\"'> and risk_level = #{riskLevel}</if>" +
            "<if test='status != null and status != \"\"'> and status = #{status}</if>" +
            "</script>")
    long count(@Param("riskLevel") String riskLevel, @Param("status") String status);

    @Update("update hr_warning_record set status = #{status} where id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Select("select count(1) from hr_warning_record where status <> 'CLOSED' and risk_level = 'HIGH'")
    long countOpenHighRisk();

    @Select("select risk_level as riskLevel, count(1) as warningCount, " +
            "sum(case when status = 'OPEN' then 1 else 0 end) as openCount, " +
            "sum(case when status = 'CLOSED' then 1 else 0 end) as closedCount " +
            "from hr_warning_record group by risk_level")
    List<Map<String, Object>> warningSummary();
}
