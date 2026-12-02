package com.kipcollo.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CustomerReportResponse {
    private String date;
    private int customers;
}
