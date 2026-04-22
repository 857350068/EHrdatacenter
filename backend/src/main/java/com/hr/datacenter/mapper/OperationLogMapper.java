package com.hr.datacenter.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface OperationLogMapper {
    @Insert("insert into sys_operation_log(module_name, operation_type, operation_desc, operator_name, operator_user_id, request_method, success_flag, cost_ms, created_at) " +
            "values(#{module}, #{operation}, #{detail}, #{operator}, 1, 'POST', 1, 0, now())")
    int insert(@Param("module") String module, @Param("operation") String operation, @Param("operator") String operator, @Param("detail") String detail);

    @Select("select id, module_name as moduleName, operation_type as operationType, operation_desc as operationDesc, operator_name as operatorName, created_at as createdAt " +
            "from sys_operation_log where deleted = 0 order by id desc limit #{offset}, #{size}")
    List<Map<String, Object>> page(@Param("offset") int offset, @Param("size") int size);

    @Select("select count(1) from sys_operation_log where deleted = 0")
    long count();
}
