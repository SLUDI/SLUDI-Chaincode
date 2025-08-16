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
    private List<String> credentialTypes;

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

    @Property
    @Setter
    private String createdAt;

    @Property
    @Setter
    private String updatedAt;

    @Property
    @Setter
    private String blockchainTxId;

    @Property
    @Setter
    private Long blockNumber;

    @Property
    @Setter
    private String revokedBy;

    @Property
    @Setter
    private String revocationReason;

    @Property
    @Setter
    private String revokedAt;

    @Property
    @Setter
    private String revocationTxId;

    @Property
    @Setter
    private Long revocationBlockNumber;

    public VerifiableCredential() {
        // Default constructor
    }

    public VerifiableCredential(List<String> context, String credentialId, List<String> type,
                                String s, String nowTime, String expirationDate,
                                CredentialSubject subject, String active, ProofData proof,
                                String nowTime1, String nowTime2, String txId, long blockNumber) {
        this.context = context;
        this.id = credentialId;
        this.credentialTypes = type;
        this.issuer = s;
        this.issuanceDate = nowTime;
        this.expirationDate = expirationDate;
        this.credentialSubject = subject;
        this.status = active;
        this.proof = proof;
        this.createdAt = nowTime1;
        this.updatedAt = nowTime2;
        this.blockchainTxId = txId;
        this.blockNumber = blockNumber;
    }
}

