package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.ChannelProvider;

import jakarta.transaction.Transactional;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ChannelProviderRepository extends JpaRepository<ChannelProvider, Long> {
	@Modifying(clearAutomatically = true)
    @Transactional(rollbackOn=Throwable.class)
    @Query(value = "update SYSTEM_CHANNEL_PROVIDER set WORK_CHAT_ID=:workChatId where id=:id", nativeQuery = true)
    void updateWorkChatIdById(Long id, Long workChatId);
}