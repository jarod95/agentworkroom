package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.WorkChat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkChatRepository extends JpaRepository<WorkChat, Long> {

    /**
     * 根据工作室ID查询所有工作聊天
     */
    public List<WorkChat> findByWorkroomId(Long workroomId);
    public List<WorkChat> findByTypeOrderByIdDesc(int type);
    public List<WorkChat> findAllByTypeOrderByIdDesc(int type);
    public List<WorkChat> findTop10ByTypeOrderByIdDesc(int type);
}
