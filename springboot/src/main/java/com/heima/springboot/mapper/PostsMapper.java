package com.heima.springboot.mapper;

import com.heima.springboot.entity.Comment;
import com.heima.springboot.entity.Likeslist;
import com.heima.springboot.entity.Posts;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PostsMapper {
    /*
    * 查询所有帖子
    * */
    @Select("SELECT * FROM `posts`")
    List<Posts> selectAll();

    /*
    * 添加帖子
    * */
    void insert(Posts posts);

    /*
    * 更新帖子
    * */
    void update(Posts posts);

    /*
    * 添加点赞列表
    * */
    void insertLikesList(Likeslist likeslist);

    /*
    * 删除点赞列表
    * */
    @Delete("delete FROM `likeslist` WHERE sid=#{sid} and pid=#{pid}")
    void deleteLikesList(int sid, int pid);

    /*
    * 添加新的评论
    * */
    void insertComment(Comment comment);

    /*
     * 根据帖子id查询对应的帖子
     * */
    @Select("select * FROM comment WHERE pid=#{pid}")
    List<Comment> selectByPid(Integer pid);

    /*
    * 下架帖子
    * */
    @Delete("DELETE FROM `posts` WHERE pid=#{pid}")
    void deleteposts(Integer pid);

    /*
     * 根据用户id查找用户所创建的帖子
     */
    @Select("select * from `posts` where sid=#{id}")
    List<Posts> selectAllByUserId(Integer id);
}
