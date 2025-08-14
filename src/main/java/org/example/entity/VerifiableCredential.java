package org.example.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

import java.util.List;

@Getter
@DataType()
@AllArgsConstructor
public final class VerifiableCredential {


    @Property
    @Setter
    private List<String> context;

    @Property
    @Setter
    private String id;

    @Property
    @Setter
    private List<String> type;

    @Property
    @Setter
    private String issuer;

    @Property
    @Setter
    private String issuanceDate;

    @Property
    @Setter
    private String expirationDate;

    @Property
    @Setter
    private CredentialSubject credentialSubject;

    @Property
    @Setter
    private String status;

    @Property
    @Setter
    private ProofData proof;

    public VerifiableCredential() {
        // Default constructor
    }
}

