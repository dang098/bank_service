package com.example.bank_service.Exception;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(999, "Loi he thong", HttpStatus.INTERNAL_SERVER_ERROR),
    ACCOUNT_EXISTED(1001, "So tai khoan da ton tai", HttpStatus.BAD_REQUEST),
    ACCOUNT_NOT_FOUND(1002, "Khong tim thay tai khoan", HttpStatus.NOT_FOUND),
    ACCOUNT_NUMBER_INVALID(1003, "So tai khoan phai tu 6 den 20 ky tu", HttpStatus.BAD_REQUEST),
    OWNER_NAME_INVALID(1004, "Ten chu tai khoan khong hop le", HttpStatus.BAD_REQUEST),
    EMAIL_INVALID(1005, "Email khong dung dinh dang", HttpStatus.BAD_REQUEST),
    BALANCE_INVALID(1006, "So du khong duoc am va khong duoc de trong", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID(1007, "Mat khau p tu 6 den 20 ki tu", HttpStatus.BAD_REQUEST),
    DOB_INVALID(1008, "Ban phai du {min} tuoi", HttpStatus.BAD_REQUEST),
    ACCOUNT_NOT_EXISTED(1009, "So tai khoan ko ton tai", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(1010, "Chua dang nhap", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1011, "Khong dc phep truy cap", HttpStatus.FORBIDDEN),
    CUSTOMER_ID_INVALID(1012, "Id khach hang khong hop le", HttpStatus.BAD_REQUEST),
    CUSTOMER_NOT_FOUND(1013, "Khong tim thay khach hang", HttpStatus.NOT_FOUND),
    USER_NOT_FOUND(1014, "Khong tim thay user", HttpStatus.NOT_FOUND),
    USERNAME_INVALID(1015, "Username khong hop le", HttpStatus.BAD_REQUEST),
    USER_EXISTED(1016, "User da ton tai", HttpStatus.BAD_REQUEST),
    CUSTOMER_EXISTED(1018, "Khach hang da ton tai", HttpStatus.BAD_REQUEST),
    PHONE_INVALID(1019, "Sdt khong hop le", HttpStatus.BAD_REQUEST),
    NATIONAL_ID_INVALID(1020, "So can cuoc khong hop le", HttpStatus.BAD_REQUEST),
    INVALID_AMOUNT(1021, "So tien phai lon hon 0", HttpStatus.BAD_REQUEST),
    INSUFFICIENT_BALANCE(1022, "So du khong du", HttpStatus.BAD_REQUEST),
    ACCOUNT_NOT_ACTIVE(1023, "Tai khoan khong hoat dong", HttpStatus.BAD_REQUEST),
    SAME_ACCOUNT_TRANSFER(1024, "Khong the chuyen cho cung mot tai khoan", HttpStatus.BAD_REQUEST);

    int code;
    String message;
    HttpStatusCode httpStatusCode;

    ErrorCode(int code, String message, HttpStatusCode httpStatusCode) {
        this.code = code;
        this.message = message;
        this.httpStatusCode = httpStatusCode;
    }
}
