package com.example.lotterysystem.dao.mapper;
import com.example.lotterysystem.dao.dataobject.Encrypt;
import com.example.lotterysystem.dao.dataobject.UserDO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper  {

    //查询邮箱绑定的人数
    @Select("select count(*) from user where email=#{email}")
    int countByMail(@Param( "email") String email);

    @Select("select count(*) from user where phone_number=#{phoneNumber}")
    int countByPhone(@Param("phoneNumber")Encrypt phoneNumber);

    @Insert( "insert into user(user_name,password,phone_number,email,identity) " +
            "values(#{userName},#{password},#{phoneNumber},#{email},#{identity})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    void insert(UserDO userDo);

    @Select("select * from user where email=#{email}")
    UserDO selectByMail(@Param("email") String email);

    @Select("select * from user where phone_number=#{phoneNumber}")
    UserDO selectByPhoneNumber(@Param("phoneNumber") Encrypt phoneNumber);

    @Select("<script> SELECT * FROM user " +
            "<if test='identity != null'>" +
            "WHERE identity = #{identity} " +
            "</if>ORDER BY id DESC</script>")

    List<UserDO> selectUserListByIdentity(@Param( "identity") String identity);
    @Select("<script>" +
            " select id from user" +
            " where id in" +
            " <foreach item='item' collection='items' open='(' separator=',' close=')'>" +
            " #{item}" +
            " </foreach>" +
            " </script>")
    List<Long> selectExistByIds(@Param("items") List<Long> ids);

    @Select("<script>" +
            " select * from user" +
            " where id in" +
            " <foreach item='item' collection='items' open='(' separator=',' close=')'>" +
            " #{item}" +
            " </foreach>" +
            " </script>")
    List<UserDO> batchSelectByIds(@Param("items") List<Long> ids);
}
