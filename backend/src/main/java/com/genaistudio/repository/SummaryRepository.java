package com.genaistudio.repository;

import com.genaistudio.entity.StudySummary;
import org.springframework.data.repository.CrudRepository;

public interface SummaryRepository extends CrudRepository<StudySummary, Long> {}
