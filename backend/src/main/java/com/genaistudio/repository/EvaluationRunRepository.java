package com.genaistudio.repository;

import com.genaistudio.entity.EvaluationRun;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface EvaluationRunRepository extends CrudRepository<EvaluationRun, Long> {
    List<EvaluationRun> findAllByOrderByCreatedAtDesc();
}
