package com.nexus.iam.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nexus.iam.entities.IamCommsConfig;

@Repository
public interface IamCommsConfigRepository extends JpaRepository<IamCommsConfig, Long> {

    Optional<IamCommsConfig> findByCommsTriggerPoint(String commsTriggerPoint);

    Optional<IamCommsConfig> findByCommsTriggerPointAndIsActiveTrue(String commsTriggerPoint);
}
