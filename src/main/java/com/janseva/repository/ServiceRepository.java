
package com.janseva.repository;

import com.janseva.model.ServiceModel;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ServiceRepository extends MongoRepository<ServiceModel,String> {
}
