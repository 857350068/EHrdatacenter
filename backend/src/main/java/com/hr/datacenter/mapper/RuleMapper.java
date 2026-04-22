package com.hr.datacenter.mapper;

import com.hr.datacenter.domain.entity.RuleItem;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface RuleMapper {
    @Select("select id, rule_code, rule_name, rule_type, status from hr_rule order by id desc limit #{offset}, #{size}")
    List<RuleItem> page(@Param("offset") int offset, @Param("size") int size);

    @Select("select count(1) from hr_rule")
    long count();

    @Insert("insert into hr_rule(rule_code, rule_name, rule_type, current_version, status, created_at, updated_at) values(#{ruleCode}, #{ruleName}, #{ruleType}, 'v1.0', 'DRAFT', now(), now())")
    int insert(RuleItem item);

    @Update("update hr_rule set status = #{status}, current_version = #{versionNo}, updated_at = now() where id = #{ruleId}")
    int publish(@Param("ruleId") Long ruleId, @Param("versionNo") String versionNo, @Param("status") String status);

    @Insert("insert into hr_rule_version(rule_id, version_no, config_json, is_active, published_by, published_at, change_note, created_by, updated_by, created_at, updated_at, deleted) " +
            "values(#{ruleId}, #{versionNo}, #{configJson}, #{isActive}, #{publishedBy}, now(), #{changeNote}, #{publishedBy}, #{publishedBy}, now(), now(), 0)")
    int insertVersion(@Param("ruleId") Long ruleId,
                      @Param("versionNo") String versionNo,
                      @Param("configJson") String configJson,
                      @Param("isActive") Integer isActive,
                      @Param("publishedBy") Long publishedBy,
                      @Param("changeNote") String changeNote);

    @Select("select config_json from hr_rule_version where rule_id = #{ruleId} and is_active = 1 and deleted = 0 order by id desc limit 1")
    String findActiveConfigJson(@Param("ruleId") Long ruleId);

    @Select("select current_version from hr_rule where id = #{ruleId} limit 1")
    String findCurrentVersion(@Param("ruleId") Long ruleId);

    @Update("update hr_rule_version set is_active = 0, updated_at = now() where rule_id = #{ruleId} and deleted = 0")
    int deactivateRuleVersions(@Param("ruleId") Long ruleId);

    @Update("update hr_rule_version set is_active = 1, updated_at = now() where rule_id = #{ruleId} and version_no = #{versionNo} and deleted = 0")
    int activateRuleVersion(@Param("ruleId") Long ruleId, @Param("versionNo") String versionNo);

    @Insert("insert into hr_rule_version_audit(rule_id, from_version, to_version, diff_json, published_by, created_at) " +
            "values(#{ruleId}, #{fromVersion}, #{toVersion}, #{diffJson}, #{publishedBy}, now())")
    int insertVersionAudit(@Param("ruleId") Long ruleId,
                           @Param("fromVersion") String fromVersion,
                           @Param("toVersion") String toVersion,
                           @Param("diffJson") String diffJson,
                           @Param("publishedBy") Long publishedBy);

    @Select("select id, rule_id as ruleId, from_version as fromVersion, to_version as toVersion, diff_json as diffJson, published_by as publishedBy, created_at as createdAt " +
            "from hr_rule_version_audit order by id desc limit #{offset}, #{size}")
    List<Map<String, Object>> pageVersionAudit(@Param("offset") int offset, @Param("size") int size);

    @Select("select count(1) from hr_rule_version_audit")
    long countVersionAudit();
}
