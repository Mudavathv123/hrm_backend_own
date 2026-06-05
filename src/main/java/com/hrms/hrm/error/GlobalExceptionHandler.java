package com.hrms.hrm.error;

import com.hrms.hrm.config.ApiResponse;

<<<<<<< HEAD
import lombok.extern.slf4j.Slf4j;
=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

<<<<<<< HEAD
import java.util.Map;

@RestControllerAdvice
@Slf4j
=======
@RestControllerAdvice
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
public class GlobalExceptionHandler {

        @ExceptionHandler(EmployeeAlreadyExistException.class)
        public ResponseEntity<ApiResponse<?>> handleEmployeeAlreadyExist(
                        EmployeeAlreadyExistException ex) {

                return ResponseEntity
                                .status(HttpStatus.CONFLICT)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ApiResponse<?>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {

                String message = "Duplicate data detected.";

                if (ex.getMessage().contains("employee_id")) {
                        message = "Employee ID already exists.";
                } else if (ex.getMessage().contains("email")) {
                        message = "Email already exists.";
                }

                return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(ApiResponse.error(message));
        }

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ApiResponse<?>> handleResourceNotFound(
                        ResourceNotFoundException ex) {

                return ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(BadCredentialsException.class)
        public ResponseEntity<ApiResponse<?>> handleBadCredentials(
                        BadCredentialsException ex) {

                return ResponseEntity
                                .status(HttpStatus.UNAUTHORIZED)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(org.springframework.security.authentication.BadCredentialsException.class)
        public ResponseEntity<ApiResponse<Void>> handleSpringBadCredentials(
                        org.springframework.security.authentication.BadCredentialsException ex) {

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(ApiResponse.error("Invalid email or password"));
        }

        @ExceptionHandler(AlreadyCheckedInException.class)
        public ResponseEntity<ApiResponse<?>> handleAlreadyCheckedIn(
                        AlreadyCheckedInException ex) {

                return ResponseEntity
                                .status(HttpStatus.CONFLICT)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(InvalidLocationException.class)
        public ResponseEntity<ApiResponse<?>> handleInvalidLocation(
                        InvalidLocationException ex) {

                return ResponseEntity
                                .status(HttpStatus.FORBIDDEN)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(LocationPermissionException.class)
        public ResponseEntity<ApiResponse<?>> handleLocationPermission(
                        LocationPermissionException ex) {

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(AttendanceNotAllowedException.class)
        public ResponseEntity<ApiResponse<?>> handleAttendanceNotAllowed(
                        AttendanceNotAllowedException ex) {

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(PayrollException.class)
        public ResponseEntity<ApiResponse<?>> handlePayroll(
                        PayrollException ex) {

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(InactiveEmployeeException.class)
        public ResponseEntity<ApiResponse<?>> handleInactiveEmployee(
                        InactiveEmployeeException ex) {

                return ResponseEntity
                                .status(HttpStatus.FORBIDDEN)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(EmployeeResignedException.class)
        public ResponseEntity<ApiResponse<?>> handleEmployeeResigned(
                        EmployeeResignedException ex) {

                return ResponseEntity
                                .status(HttpStatus.FORBIDDEN)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(AlreadyCheckedOutException.class)
        public ResponseEntity<ApiResponse<?>> handleAlreadyCheckedOut(
                        AlreadyCheckedOutException ex) {

                return ResponseEntity
                                .status(HttpStatus.CONFLICT)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(UserNotFoundException.class)
        public ResponseEntity<ApiResponse<?>> handleUserNotFound(
                        UserNotFoundException ex) {

                return ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(FileUploadException.class)
        public ResponseEntity<ApiResponse<?>> handleFileUpload(
                        FileUploadException ex) {

                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(InvalidTokenException.class)
        public ResponseEntity<ApiResponse<?>> handleInvalidToken(
                        InvalidTokenException ex) {

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(InactiveUserException.class)
        public ResponseEntity<ApiResponse<?>> handleInactiveUser(
                        InactiveUserException ex) {

                return ResponseEntity
                                .status(HttpStatus.FORBIDDEN)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(HolidayAlreadyExistsException.class)
        public ResponseEntity<ApiResponse<?>> handleHolidayAlreadyExists(
                        HolidayAlreadyExistsException ex) {

                return ResponseEntity
                                .status(HttpStatus.CONFLICT)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(PayslipGenerationException.class)
        public ResponseEntity<ApiResponse<?>> handlePayslipGeneration(
                        PayslipGenerationException ex) {

                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(ApiResponse.error(ex.getMessage()));
        }

        @ExceptionHandler(LogoNotFoundException.class)
        public ResponseEntity<ApiResponse<?>> handleLogoNotFound(
                        LogoNotFoundException ex) {

                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(ApiResponse.error(ex.getMessage()));
        }

<<<<<<< HEAD

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ApiResponse<?>> handleIllegalArgument(IllegalArgumentException ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error(ex.getMessage(), HttpStatus.BAD_REQUEST.value()));
        }

        @ExceptionHandler(IllegalStateException.class)
        public ResponseEntity<ApiResponse<?>> handleIllegalState(IllegalStateException ex) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(ApiResponse.error(ex.getMessage(), HttpStatus.CONFLICT.value()));
        }


=======
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponse<?>> handleAllExceptions(Exception ex) {

                ex.printStackTrace();

<<<<<<< HEAD
//                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                        .body(ApiResponse.error("Something went wrong. Please try again."));

                log.error("Exception occurred: ", ex);

                return ResponseEntity.status(500).body(
                        (ApiResponse<?>) Map.of(
                                "message", ex.getMessage(),
                                "error", ex.getClass().getSimpleName(),
                                "statusCode", 500
                        )
                );
        }


=======
                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(ApiResponse.error("Something went wrong. Please try again."));
        }
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
}
