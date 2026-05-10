package com.heima.springboot.service;

import com.heima.springboot.entity.Comment;
import com.heima.springboot.entity.Likeslist;
import com.heima.springboot.entity.Posts;
import com.heima.springboot.mapper.PostsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostsService {
    @Autowired
    private PostsMapper postsMapper;
    /*
    * 查询所有帖子
    * */
    public List<Posts> selectAll() {
        return postsMapper.selectAll();
    }

    /*
    * 发布帖子
    * */
    public void insert(Posts posts) {
        postsMapper.insert(posts);
    }

    /*
    * 更新帖子
    * */
    public void update(Posts posts) {
        postsMapper.update(posts);
    }

    /*
    * 添加点赞列表
    * */
    public void insertLikesList(Likeslist likeslist) {
        postsMapper.insertLikesList(likeslist);
    }

    /*
    * 删除点赞列表
    * */
    public void deleteLikesList(int sid, int pid) {
        postsMapper.deleteLikesList(sid, pid);
    }

    /*
    * 添加新的评论
    * */
    public void insertComment(Comment comment) {postsMapper.insertComment(comment);}

    /*
    * 根据帖子id查询对应的帖子
    * */
    public List<Comment> selectByPid(Integer pid) {
        return postsMapper.selectByPid(pid);
    }

    /*
    * 下架帖子
    * */
    public void deleteposts(Integer pid) {postsMapper.deleteposts(pid);}

    /*
     * 根据用户id查找用户所创建的帖子
     */
    public List<Posts> selectAllByUserId(Integer id) {
        List<Posts> list= postsMapper.selectAllByUserId(id);
        return list;
    }
}
