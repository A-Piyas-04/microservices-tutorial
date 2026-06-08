package com.example.employee_service.employee_service.repository;


import com.example.employee_service.employee_service.entity.Employee;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EmployeeRepository extends MongoRepository<Employee, String> {

    Employee findEmployeeById(String userId);
}
