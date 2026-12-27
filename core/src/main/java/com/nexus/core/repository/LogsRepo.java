package com.nexus.core.repository;

import com.nexus.core.model.entities.Logs;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogsRepo extends JpaRepository<Logs, Long> {

}
