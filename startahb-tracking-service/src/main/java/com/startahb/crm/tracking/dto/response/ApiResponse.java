//package com.startahb.crm.attendance.dto.response;
//
//import lombok.AllArgsConstructor;
//import lombok.Data;
//
//@Data
//@AllArgsConstructor
//public class ApiResponse {
//    private boolean success;
//    private String message;
//}
package com.startahb.crm.tracking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;
    private int statusCode;

    // success response
    public static <T> ApiResponse<T> success(String message, T data, int statusCode) {
        return new ApiResponse<>(true, message, data, statusCode);
    }

    // failure response
    public static <T> ApiResponse<T> failure(String message, int statusCode) {
        return new ApiResponse<>(false, message, null, statusCode);
    }
}
