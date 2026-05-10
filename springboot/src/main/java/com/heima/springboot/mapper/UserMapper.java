package com.heima.springboot.mapper;

import com.heima.springboot.entity.Attentionlist;
import com.heima.springboot.entity.Likeslist;
import com.heima.springboot.entity.User;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper {
    /*
    * 通过用户名来查询对应的用户
    * */
    @Select("select * from `user` where phone=#{phone}")
    User selectByPhone(String phone);

    /*
    * 保存用户到数据库
    * */
    void insert(User user);

    /*
    * 根据id查询用户
    * */
    @Select("select * FROM `user` where id=#{id}")
    User selectById(Integer id);

    /*
    * 更新用户信息
    * */
    void update(User user);

    /*
    * 根据用户的id查找对应的点赞列表
    * */
    @Select("select * FROM `likeslist` where sid=#{id}")
    List<Likeslist> selectLikesList(Integer id);

    /*
    * 添加新的列表数据
    * */
    void insertAttention(Attentionlist attentionlist);

    /*
    * 删除关注数据
    * */
    @Delete("DELETE FROM `attentionlist` WHERE sid=#{sid} and bsid=#{bsid}")
    void deleteAttentionList(int sid, int bsid);

    /*
    * 根据用户id查找对应的关注列表
    * */
    @Select("select * FROM `attentionlist` WHERE  sid=#{sid}")
    List<Attentionlist> selectAttentionById(Integer sid);

    /*
    * 积分前十的用户信息
    * */
    @Select("SELECT * FROM `user`ORDER BY points DESC LIMIT 10")
    List<User> selectrankpoints();

    /*
     * 根据昵称来查找用户
     * */
    @Select("SELECT * FROM `user` WHERE  username=#{name}")
    List<User> selectByName(String name);

    /*
     * 通过用户id查询用户排名
     */
    @Select("select t.rk from (select a.*,rank() over(order by `points` desc,`id` asc ) rk from user a) t where t.id=#{userId}")
    Integer queryUserRankByUserId(Integer userId);
}
