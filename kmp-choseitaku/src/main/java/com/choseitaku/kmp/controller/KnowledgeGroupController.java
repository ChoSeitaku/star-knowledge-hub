package com.choseitaku.kmp.controller;

import com.choseitaku.kmp.entity.KnowledgeGroup;
import com.choseitaku.kmp.service.KnowledgeGroupService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/kmp/knowledgeGroup")
public class KnowledgeGroupController extends BaseController {

    @Autowired
    private KnowledgeGroupService knowledgeGroupService;

    //分页及带条件的查询
    @GetMapping("/list")
    public TableDataInfo getPageList(@RequestParam Long pageNum, @RequestParam Long pageSize,String knowledgeGroupName){
        //调用KnowledgeGroupService中分页及带条件查询的方法
        TableDataInfo tableDataInfo = knowledgeGroupService.getPageList(pageNum,pageSize,knowledgeGroupName);
        return tableDataInfo;
    }

    //添加知识组
    @PostMapping
    public AjaxResult add(@RequestBody KnowledgeGroup knowledgeGroup){
        //获取登录的用户id
        Long userId = getUserId();
        //给知识组对象设置创建人id
        knowledgeGroup.setCreateUserId(userId);
        //调用KnowledgeGroupService中的添加知识组的方法
        Long id = knowledgeGroupService.saveKnowledgeGroup(knowledgeGroup);
        return AjaxResult.success(id);
    }

}
