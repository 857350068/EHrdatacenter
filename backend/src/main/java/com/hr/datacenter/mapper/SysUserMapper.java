package com.hr.datacenter.mapper;

import com.hr.datacenter.domain.entity.SysUser;
import org.apache.ibatis.annotations.*;

@Mapper
public interface SysUserMapper {
    @Select("select u.id, u.username, u.password_hash, u.real_name, u.dept_id, u.status, " +
            "coalesce(r.data_scope, 'SELF') as data_scope " +
            "from sys_user u " +
            "left join sys_user_role ur on u.id = ur.user_id " +
            "left join sys_role r on ur.role_id = r.id " +
            "where u.username = #{username} and u.deleted = 0 limit 1")
    SysUser findByUsername(String username);

    @Select("select u.id, u.username, u.password_hash, u.real_name, u.dept_id, u.status, " +
            "coalesce(r.data_scope, 'SELF') as data_scope " +
            "from sys_user u " +
            "left join sys_user_role ur on u.id = ur.user_id " +
            "left join sys_role r on ur.role_id = r.id " +
            "where u.id = #{id} and u.deleted = 0 limit 1")
    SysUser findById(Long id);

    @Insert("insert into sys_user(username, password_hash, real_name, mobile, email, dept_id, status, deleted, created_at, updated_at) " +
            "values(#{username}, #{passwordHash}, #{realName}, #{mobile}, #{email}, #{deptId}, 1, 0, now(), now())")
    int insert(SysUser user);

    @Insert("insert into sys_user_role(user_id, role_id, created_at) values(#{userId}, #{roleId}, now())")
    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);
}
