package startup.backend.service;

import startup.backend.dto.ApiResponse;
import startup.backend.dto.emp.EmployeeRequest;
import startup.backend.dto.emp.EmployeeResponse;
import startup.backend.dto.emp.PagedResponse;
import startup.backend.dto.emp.UpdateEmployeRequest;

import java.util.List;
import java.util.Map;

public interface EmployeeService {

      ApiResponse<Map<String,Long>> addEmployee(EmployeeRequest employeeRequest);

      EmployeeResponse getEmployee(Long empId); // reading empId externally mandatory for both org and admin clicks...

     void updateEmployeeDetails(Long empId, UpdateEmployeRequest updateEmployeRequest);
     void deleteEmployee(Long empId);

     // if org clicks on view all ems he has to see all his emp without sending orgId. needs to taken from token
    // if admin clicks on org then he has to see all ems where external org id is need
    //TODO:  check role if org read from token , if admin externally
    PagedResponse<EmployeeResponse> getAllEmployees(Long orgId, Integer pageNumber);


}
