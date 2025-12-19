package com.fintech.wallet.walletservice.model.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ResponseCode {

    _00("00", "Success"),
    _55("55", "System Error"),
    _99("99", "Bad Request");

    private final String code;
    private final String message;

    ResponseCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
