package com.valencia.dataspaces.ports.outbound;

public interface AliaLegalValidatorPort {
    String redactAndValidate(String semanticPayload);
}
