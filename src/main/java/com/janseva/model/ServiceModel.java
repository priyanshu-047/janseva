
package com.janseva.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection="services")
public class ServiceModel {

 @Id
 private String id;

 @NotBlank(message = "Service name is required.")
 @Size(max = 100, message = "Service name must be at most 100 characters.")
 private String name;

 @Size(max = 500, message = "Description must be at most 500 characters.")
 private String description;

 @NotNull(message = "Price is required.")
 @PositiveOrZero(message = "Price must be 0 or greater.")
 private Double price;

 public String getId(){ return id; }
 public void setId(String id){ this.id=id; }

 public String getName(){ return name; }
 public void setName(String name){ this.name=name == null ? null : name.trim(); }

 public String getDescription(){ return description; }
 public void setDescription(String description){ this.description=description == null ? null : description.trim(); }

 public Double getPrice(){ return price; }
 public void setPrice(Double price){ this.price=price; }

}
