package com.siem.repository;

import com.siem.model.Alert;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AlertRepository extends MongoRepository<Alert, String> {

    List<Alert> findBySourceIp(String sourceIp);
}
