package com.hr.datacenter.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ApprovalMapper {
    @Insert("insert into hr_approval_request(business_type, business_id, business_key, title, content_json, status, applicant_user_id, current_approver_user_id, created_at, updated_at, deleted) " +
            "values(#{businessType}, #{businessId}, #{businessKey}, #{title}, #{contentJson}, 'PENDING', #{applicantUserId}, #{approverUserId}, now(), now(), 0)")
    int insertRequest(@Param("businessType") String businessType,
                      @Param("businessId") Long businessId,
                      @Param("businessKey") String businessKey,
                      @Param("title") String title,
                      @Param("contentJson") String contentJson,
                      @Param("applicantUserId") Long applicantUserId,
                      @Param("approverUserId") Long approverUserId);

    @Select("select id, business_type as businessType, business_id as businessId, business_key as businessKey, title, content_json as contentJson, status, applicant_user_id as applicantUserId, current_approver_user_id as currentApproverUserId, decided_at as decidedAt, decision_note as decisionNote, created_at as createdAt " +
            "from hr_approval_request where deleted = 0 order by id desc limit #{offset}, #{size}")
    List<Map<String, Object>> page(@Param("offset") int offset, @Param("size") int size);

    @Select("select count(1) from hr_approval_request where deleted = 0")
    long count();

    @Select("select id, business_type as businessType, business_id as businessId, business_key as businessKey, title, content_json as contentJson, status from hr_approval_request where id = #{id} and deleted = 0 limit 1")
    Map<String, Object> findById(@Param("id") Long id);

    @Update("update hr_approval_request set status = #{status}, decided_by = #{decidedBy}, decided_at = now(), decision_note = #{decisionNote}, updated_at = now() where id = #{id} and deleted = 0")
    int decide(@Param("id") Long id, @Param("status") String status, @Param("decidedBy") Long decidedBy, @Param("decisionNote") String decisionNote);

    @Insert("insert into hr_approval_record(request_id, action, actor_user_id, actor_name, action_note, created_at) " +
            "values(#{requestId}, #{action}, #{actorUserId}, #{actorName}, #{actionNote}, now())")
    int insertRecord(@Param("requestId") Long requestId,
                     @Param("action") String action,
                     @Param("actorUserId") Long actorUserId,
                     @Param("actorName") String actorName,
                     @Param("actionNote") String actionNote);
}
