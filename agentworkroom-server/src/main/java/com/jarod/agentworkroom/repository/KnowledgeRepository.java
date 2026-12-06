package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.Knowledge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KnowledgeRepository extends JpaRepository<Knowledge, Long> {

    /**
     * 根据名称查询知识库
     */
    Knowledge findByName(String name);

    /**
     * 根据文件路径查询知识库
     */
    Knowledge findByFilePath(String filePath);
}