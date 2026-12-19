package com.example.azurefunction.handler;

import com.example.azurefunction.dto.EmployeeRequest;
import com.example.azurefunction.dto.EmployeeResponse;
import com.example.azurefunction.exception.EmployeeNotFoundException;
import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.AuthorizationLevel;
import com.microsoft.azure.functions.annotation.BindingName;
import com.microsoft.azure.functions.annotation.FunctionName;
import com.microsoft.azure.functions.annotation.HttpTrigger;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;


@Component
public class EmployeeHandler {

    private final java.util.function.Function<EmployeeRequest, EmployeeResponse> saveEmp;
    private final java.util.function.Function<Void, java.util.List<EmployeeResponse>> findAllEmp;
    private final java.util.function.Function<Long, EmployeeResponse> findEmpById;
    private final java.util.function.Function<String, java.util.List<EmployeeResponse>> findEmpByName;
    private final java.util.function.Function<Long, Void> deleteEmpById;
    private final java.util.function.Function<EmployeeRequest, EmployeeResponse> updateEmp;

    public EmployeeHandler(
            @Qualifier("saveEmp") java.util.function.Function<EmployeeRequest, EmployeeResponse> saveEmp,
            @Qualifier("findAllEmp") java.util.function.Function<Void, java.util.List<EmployeeResponse>> findAllEmp,
            @Qualifier("findEmpById") java.util.function.Function<Long, EmployeeResponse> findEmpById,
            @Qualifier("findEmpByName") java.util.function.Function<String, java.util.List<EmployeeResponse>> findEmpByName,
            @Qualifier("deleteEmpById") java.util.function.Function<Long, Void> deleteEmpById,
            @Qualifier("updateEmp") java.util.function.Function<EmployeeRequest, EmployeeResponse> updateEmp) {
        this.saveEmp = saveEmp;
        this.findAllEmp = findAllEmp;
        this.findEmpById = findEmpById;
        this.findEmpByName = findEmpByName;
        this.deleteEmpById = deleteEmpById;
        this.updateEmp = updateEmp;
    }

    @FunctionName("saveEmployee")
    public HttpResponseMessage saveEmployee(
            @HttpTrigger(
                    name = "saveEmployee",
                    methods = {HttpMethod.POST},
                    authLevel = AuthorizationLevel.ANONYMOUS)
            HttpRequestMessage<Optional<EmployeeRequest>> request, ExecutionContext context) {
        return withGlobalExceptionHandling(request, () -> {
            context.getLogger().info("Using Java (" + System.getProperty("java.version") + ")");
            EmployeeResponse employeeResponse = saveEmp.apply(request.getBody().orElse(null));
            return request.createResponseBuilder(HttpStatus.OK)
                    .body(employeeResponse)
                    .build();
        });
    }

    @FunctionName("findAllEmployee")
    public HttpResponseMessage findAllEmployee(
            @HttpTrigger(
                    name = "findAllEmployee",
                    methods = {HttpMethod.GET},
                    authLevel = AuthorizationLevel.ANONYMOUS)
            HttpRequestMessage<Optional<String>> request, ExecutionContext context) {
        return withGlobalExceptionHandling(request, () -> {
            context.getLogger().info("Using Java (" + System.getProperty("java.version") + ")");
            @SuppressWarnings("unchecked")
            List<EmployeeResponse> employeeResponse = findAllEmp.apply(null);
            return request.createResponseBuilder(HttpStatus.OK)
                    .body(employeeResponse)
                    .build();
        });
    }
    
    @FunctionName("findEmployeeById")
    public HttpResponseMessage findEmployeeById(
            @HttpTrigger(
                    name = "findEmployeeById",
                    methods = {HttpMethod.GET},
                    authLevel = AuthorizationLevel.ANONYMOUS,
                    route = "findEmployeeById/{id}")
            HttpRequestMessage<Optional<String>> request,
            @BindingName("id") Long id,
            ExecutionContext context) {
        return withGlobalExceptionHandling(request, () -> {
            context.getLogger().info("Using Java (" + System.getProperty("java.version") + ")");
            EmployeeResponse employeeResponse =
                    findEmpById.apply(id);
            return request.createResponseBuilder(HttpStatus.OK)
                    .body(employeeResponse)
                    .build();
        });
    }

    @FunctionName("findEmployeeByName")
    public HttpResponseMessage findEmployeeByName(
            @HttpTrigger(
                    name = "findEmployeeByName",
                    methods = {HttpMethod.GET},
                    authLevel = AuthorizationLevel.ANONYMOUS,
                    route = "findEmployeeByName")
            HttpRequestMessage<Optional<String>> request,
            ExecutionContext context) {
        return withGlobalExceptionHandling(request, () -> {
            context.getLogger().info("Using Java (" + System.getProperty("java.version") + ")");
            String name = request.getQueryParameters().get("name");
            if (name == null || name.isBlank()) {
                return request.createResponseBuilder(HttpStatus.BAD_REQUEST)
                        .body("Query param 'name' is required.")
                        .build();
            }
            @SuppressWarnings("unchecked")
            List<EmployeeResponse> employeeResponse =
                    findEmpByName.apply(name);
            return request.createResponseBuilder(HttpStatus.OK)
                    .body(employeeResponse)
                    .build();
        });
    }

    @FunctionName("deleteEmployeeById")
    public HttpResponseMessage deleteEmployeeById(
            @HttpTrigger(
                    name = "deleteEmployeeById",
                    methods = {HttpMethod.DELETE},
                    authLevel = AuthorizationLevel.ANONYMOUS,
                    route = "deleteEmployeeById/{id}")
            HttpRequestMessage<Optional<String>> request,
            @BindingName("id") Long id,
            ExecutionContext context) {
        return withGlobalExceptionHandling(request, () -> {
            context.getLogger().info("Using Java (" + System.getProperty("java.version") + ")");
            deleteEmpById.apply(id);
            return request.createResponseBuilder(HttpStatus.OK)
                    .body(Map.of("message", "Employee deleted successfully"))
                    .build();
        });
    }

    @FunctionName("updateEmployee")
    public HttpResponseMessage updateEmployee(
            @HttpTrigger(
                    name = "updateEmployee",
                    methods = {HttpMethod.PUT},
                    authLevel = AuthorizationLevel.ANONYMOUS,
                    route = "updateEmployee/{id}")
            HttpRequestMessage<Optional<EmployeeRequest>> request, @BindingName("id") Long id, ExecutionContext context) {
        return withGlobalExceptionHandling(request, () -> {
            context.getLogger().info("Using Java (" + System.getProperty("java.version") + ")");
            EmployeeRequest employeeRequest = request.getBody().orElse(null);
            if (employeeRequest == null) {
                return request.createResponseBuilder(HttpStatus.BAD_REQUEST)
                        .body("Request body is required.")
                        .build();
            }
            employeeRequest = new EmployeeRequest(id, employeeRequest.name());
            EmployeeResponse employeeResponse = updateEmp.apply(employeeRequest);
            return request.createResponseBuilder(HttpStatus.OK)
                    .body(employeeResponse)
                    .build();
        });
    }

    private HttpResponseMessage withGlobalExceptionHandling(
            HttpRequestMessage<?> request,
            Supplier<HttpResponseMessage> action) {
        try {
            return action.get();
        } catch (Exception exception) {
            EmployeeNotFoundException employeeNotFoundException = findEmployeeNotFoundException(exception);
            if (employeeNotFoundException != null) {
                return request.createResponseBuilder(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", employeeNotFoundException.getMessage()))
                        .build();
            }
            throw exception;
        }
    }

    private EmployeeNotFoundException findEmployeeNotFoundException(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof EmployeeNotFoundException exception) {
                return exception;
            }
            current = current.getCause();
        }
        return null;
    }

}
