package com.janseva.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.janseva.model.Application;

import java.util.List;

public interface ApplicationRepository extends MongoRepository<Application, String> {

    List<Application> findByUsername(String username);
}