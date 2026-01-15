package server.database;

import commons.PreparationStep;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PreparationStepRepository extends JpaRepository<PreparationStep, Long> {
} //defines queries that interact with the database
