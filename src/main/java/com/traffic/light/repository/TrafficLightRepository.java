package com.traffic.light.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.traffic.light.entity.TrafficLight;
import com.traffic.light.enums.Direction;

@Repository
public interface TrafficLightRepository extends JpaRepository<TrafficLight, Long> {
    Optional<TrafficLight> findByDirection(Direction direction);
}
