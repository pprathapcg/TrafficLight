package com.traffic.light.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.traffic.light.entity.StateChangeHistory;
import com.traffic.light.enums.Direction;

@Repository
public interface StateChangeHistoryRepository extends JpaRepository<StateChangeHistory, Long> {
    List<StateChangeHistory> findByDirectionOrderByChangedAtDesc(Direction direction);
    List<StateChangeHistory> findAllByOrderByChangedAtDesc();
}
