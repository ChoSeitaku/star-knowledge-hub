package com.choseitaku.kmp.service;

import com.choseitaku.kmp.entity.KnowledgeGroup;
import com.baomidou.mybatisplus.spring.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;

public interface KnowledgeGroupService extends IService<KnowledgeGroup> {
    /**
     * 分页及带条件查询的方法
     * @param pageNum 当前页
     * @param pageSize 每页显示的条数
     * @param knowledgeGroupName 知识组名称查询条件
     * @return
     */
    TableDataInfo getPageList(Long pageNum, Long pageSize, String knowledgeGroupName);

    /**
     * 添加知识组的方法
     * @param knowledgeGroup
     * @return
     */
    Long saveKnowledgeGroup(KnowledgeGroup knowledgeGroup);
}
