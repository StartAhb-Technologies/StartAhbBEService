package startup.backend.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import startup.backend.constants.CRMConstants;
import startup.backend.dto.*;
import startup.backend.dto.emp.*;
import startup.backend.entity.Employee;
import startup.backend.exception.InternalServerException;
import startup.backend.exception.ResourceNotFoundException;
import startup.backend.feignClient.AuthServiceClient;
import startup.backend.feignClient.OrganizationFeignClient;
import startup.backend.repository.EmployeeRepository;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static startup.backend.constants.CRMConstants.EMP_PAGE_SIZE;


@Service
public class EmployeeServiceImpl implements EmployeeService{

    private final AuthServiceClient authServiceClient;

    private final EmployeeRepository employeeRepository;

    private final OrganizationFeignClient organizationFeignClient;

    @Autowired
    public EmployeeServiceImpl(AuthServiceClient authServiceClient, EmployeeRepository employeeRepository, OrganizationFeignClient organizationFeignClient) {
        this.authServiceClient = authServiceClient;
        this.employeeRepository = employeeRepository;
        this.organizationFeignClient = organizationFeignClient;
    }

    @Override
    public ApiResponse<Map<String,Long>> addEmployee(EmployeeRequest employeeRequest) {

        ApiResponse<Map<String, String>> response= authServiceClient.registerUser(buildSignUpRequest(employeeRequest)).getBody();

        if(!response.isSuccess())
        {
            throw new InternalServerException("Some thing went wrong.Please try again..");
        }
        Employee employee=employeeRepository.save(buildEmployeeEntity(employeeRequest,Long.valueOf(response.getData().get("userId"))));

        return ApiResponse.success("Employee Added successfully..",Map.of("employeeId",employee.getId()),201);
    }

    private SignupRequest buildSignUpRequest(EmployeeRequest employeeRequest) {
        SignupRequest signupRequest = new SignupRequest();
        signupRequest.setUsername(employeeRequest.getEmail());
        signupRequest.setEmail(employeeRequest.getEmail());
        signupRequest.setMobile_no(employeeRequest.getMobile_no());
        signupRequest.setLocation(employeeRequest.getLocation());
        signupRequest.setBio(employeeRequest.getBio());
        signupRequest.setPassword(employeeRequest.getPassword());
        signupRequest.setRole(employeeRequest.getRole());
        return signupRequest;
    }
    private Employee buildEmployeeEntity(EmployeeRequest employeeRequest, Long userId)
    {
       return Employee.builder()
                .firstname(employeeRequest.getFirstname())
                .LastName(employeeRequest.getLastName())
                .orgId(getCurrentLoggedInOrgId()) // it should add from authentication object  ||y Org App from userid -> get Org id and link it
                .designation(employeeRequest.getDesignation())
                .department(employeeRequest.getDepartment())
                .userId(userId)
                .build();
    }
    private Long getCurrentLoggedInOrgId()
    {
       return organizationFeignClient.getOrganizationId()
               .getBody()
               .getData()
               .get("orgId");
    }

    @Override
    public EmployeeResponse getEmployee(Long empId) {
        Employee employee=getEmployeeById(empId);
        return mapToEmployeeResponse(employee);
    }

    @Override
    public void updateEmployeeDetails(Long empId, UpdateEmployeRequest updateEmployeRequest) {
        Employee employee = getEmployeeById(empId);
        if (isAuthServiceUpdateRequired(updateEmployeRequest)) {
            authServiceClient.updateUserDetails(employee.getUserId(), buildUpdatedUserDetails(updateEmployeRequest));
        }
        if (isEmployeUpdateRequired(updateEmployeRequest)) {
            Optional.ofNullable(updateEmployeRequest.getFirstname()).ifPresent(employee::setFirstname);
            Optional.ofNullable(updateEmployeRequest.getLastName()).ifPresent(employee::setLastName);
            Optional.ofNullable(updateEmployeRequest.getDesignation()).ifPresent(employee::setDesignation);
            Optional.ofNullable(updateEmployeRequest.getDepartment()).ifPresent(employee::setDepartment);
            employeeRepository.save(employee);
        }
    }

    private Employee getEmployeeById(Long empId)
    {
        return employeeRepository.findById(empId).orElseThrow(() -> new ResourceNotFoundException("Employee not found with this id"));
    }
    private UpdatedUserDetails buildUpdatedUserDetails(UpdateEmployeRequest updateEmployeRequest)
    {
        return UpdatedUserDetails.builder()
                .bio(updateEmployeRequest.getBio())
                .mobileNo(updateEmployeRequest.getMobile_no())
                .status(updateEmployeRequest.getStatus())
                .location(updateEmployeRequest.getLocation()).build();
    }
    private static boolean isAuthServiceUpdateRequired(UpdateEmployeRequest updateEmployeRequest)
    {
        return Objects.nonNull(updateEmployeRequest.getBio()) ||
                Objects.nonNull(updateEmployeRequest.getMobile_no()) ||
                Objects.nonNull(updateEmployeRequest.getStatus()) ||
                Objects.nonNull(updateEmployeRequest.getLocation());

    }
    private static boolean isEmployeUpdateRequired(UpdateEmployeRequest updateEmployeRequest)
    {
        return Objects.nonNull(updateEmployeRequest.getFirstname()) ||
                Objects.nonNull(updateEmployeRequest.getLastName()) ||
                Objects.nonNull(updateEmployeRequest.getDepartment()) ||
                Objects.nonNull(updateEmployeRequest.getDesignation());

    }

    @Override
    @Transactional
    public void deleteEmployee(Long empId) {
        // delete basic details
        Employee emp =getEmployeeById(empId);
        ResponseEntity<ApiResponse<Void>> response = authServiceClient.deleteUserById(emp.getUserId());
        if(response.getStatusCode().is2xxSuccessful() && Objects.nonNull(response.getBody()) && response.getBody().isSuccess()) {
            employeeRepository.delete(emp);
        }
    }


   // Note: Added Pagination here

    @Override
    public PagedResponse<EmployeeResponse> getAllEmployees(Long orgId,Integer pageNumber) {
        Page<Object[]> result=employeeRepository.findByOrgIdWithPagenation(orgId, PageRequest.of(pageNumber,EMP_PAGE_SIZE));

//        if(result.getContent().isEmpty())
//        {
//          throw new ResourceNotFoundException("Organization not found with this id");
//        }
        List<EmployeeResponse> content=result.stream().map(this::mapToEmployeeResponse).toList();
 // content is empty if org doesn't have emps..
        return mapToPagedResponse(content,result);
    }

    // Generic method -> which accepts content  and Page Object which contains some meta data like remaining pages,total pages ect..

    private <T,R> PagedResponse<T> mapToPagedResponse(List<T> content,Page<R> pageMetaData)
    {
        return PagedResponse.<T>builder()
                .content(content)
                .pageNumber(pageMetaData.getNumber())
                .pageSize(EMP_PAGE_SIZE)
                .totalElements(pageMetaData.getNumberOfElements())
                .totalPages(pageMetaData.getTotalPages())
                .hasNext(pageMetaData.hasNext())
                .isLast(pageMetaData.isLast())
                .build();
    }


    private EmployeeResponse mapToEmployeeResponse(Employee employee)
    {
        return EmployeeResponse.builder()
                .id(employee.getId())
                .firstname(employee.getFirstname())
                .LastName(employee.getLastName())
                .designation(employee.getDesignation())
                .department(employee.getDepartment())
                .build();
    }
    private EmployeeResponse mapToEmployeeResponse(Object[] result)  // Method Overloading UseCase
    {
        //e.id,e.firstname,e.last_name,e.department,e.designation
        return EmployeeResponse.builder()
                .id((Long)result[0])
                .firstname((String)result[1])
                .LastName((String)result[2])
                .designation((String)result[3])
                .department((String)result[4])
                .build();
    }

}
