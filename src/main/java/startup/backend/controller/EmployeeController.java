package startup.backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import startup.backend.dto.ApiResponse;
import startup.backend.dto.emp.EmployeeRequest;
import startup.backend.dto.emp.EmployeeResponse;
import startup.backend.dto.emp.PagedResponse;
import startup.backend.dto.emp.UpdateEmployeRequest;
import startup.backend.service.EmployeeService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/emp")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping()
    @PreAuthorize("hasRole('ROLE_ORG')")
    public ResponseEntity<ApiResponse<Map<String,Long>>> addEmployee(@RequestBody EmployeeRequest employeeRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.addEmployee(employeeRequest));
    }
    @GetMapping(path="/{empId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_ORG')")  // as we want to allow even admin to see
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployee(@PathVariable("empId") Long empId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Employee Details retried successfully",employeeService.getEmployee(empId),200));
    }

    // for Update emp details -> only by Org
    @PutMapping(path="/{empId}")
    @PreAuthorize("hasRole('ROLE_ORG')")
    public ResponseEntity<ApiResponse<Void>> UpdateEmployee(@PathVariable("empId") Long empId, @RequestBody UpdateEmployeRequest updateEmployeRequest) {
        employeeService.updateEmployeeDetails(empId,updateEmployeRequest);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success("Employee Details updated successfully",null,200));
    }
    // for delete emp details -> only by Org
    @DeleteMapping(path="/{empId}")
    @PreAuthorize("hasRole('ROLE_ORG')")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable("empId") Long empId) {
         employeeService.deleteEmployee(empId);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success("Employee Deleted successfully", null,200));
    }


    // Applying pagination

    @GetMapping()
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_ORG')")      //. Spring Data interprets page index zero-based, so default 0 means the first page
    public ResponseEntity<ApiResponse<PagedResponse<EmployeeResponse>>> getAllEmployeeOfOrganization(@RequestParam(name="orgId",required = true) Long orgId, @RequestParam(name="page",required = false) Integer pageNumber) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Employees Details retried successfully",employeeService.getAllEmployees(orgId,pageNumber),200));
    }
}
