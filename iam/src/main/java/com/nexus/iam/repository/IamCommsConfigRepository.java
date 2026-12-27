package com.nexus.iam.repository;

import com.nexus.iam.entities.IamCommsConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IamCommsConfigRepository extends JpaRepository<IamCommsConfig, Long> {

    Optional<IamCommsConfig> findByCommsTriggerPoint(String commsTriggerPoint);

    Optional<IamCommsConfig> findByCommsTriggerPointAndIsActiveTrue(String commsTriggerPoint);
}
