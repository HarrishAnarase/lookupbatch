package com.wipro.batch.data;



import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class BankDetails {

    private int bankId;
    private String resourceId;
    private String bankEntityId;
    private String bankName;
    private String countryCode;
    private String countryName;
    private String swiftCode;
    private String address;

}

