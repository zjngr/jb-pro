package com.heima.springboot.service;

import com.heima.springboot.entity.ActionLibrary;
import com.heima.springboot.mapper.ActionLibraryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActionLibraryService {
    @Autowired
    private ActionLibraryMapper actionLibraryMapper;


    /*
    * 添加新的动作
    * */
    public void insertAction(ActionLibrary actionLibrary) {actionLibraryMapper.insertAction(actionLibrary);}

    /*
    * 删除旧的数据
    * */
    public void deleteActionByAid(Integer aid) {actionLibraryMapper.deleteActionByAid(aid);}


    /*
    * 获取所有的数据
    * */
    public List<ActionLibrary> selectALL() {return actionLibraryMapper.selectALL();}
}
