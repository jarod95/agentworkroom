package com.jarod.agentworkroom.repository;

import com.jarod.agentworkroom.model.ChannelProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChannelProviderRepository extends JpaRepository<ChannelProvider, Long> {
}