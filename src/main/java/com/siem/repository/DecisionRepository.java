package com.siem.repository;

import com.siem.model.Decision;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DecisionRepository extends MongoRepository<Decision, String> {

    List<Decision> findByIpOrderByCreatedAtDesc(String ip);
}
