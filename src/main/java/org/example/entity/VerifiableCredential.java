/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.example.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@DataType()
@AllArgsConstructor
@JsonPropertyOrder({
        "context", "id", "credentialTypes", "issuer", "issuanceDate", "expirationDate",
        "credentialSubjectHash", "credentialSubjectIpfsHash", "status", "proof",
        "createdAt", "updatedAt", "blockchainTxId", "blockNumber", "revokedBy",
        "revocationReason", "revokedAt", "revocationTxId", "revocationBlockNumber"
})
public class VerifiableCredential {

    @Property
    private List<String> context = new ArrayList<>();

    @Property
    private String id;

    @Property
    private List<String> credentialTypes = new ArrayList<>();

    @Property
    private String issuer;

    @Property
    private String issuanceDate;

    @Property
    private String expirationDate;

    @Property
    private String subjectDID;

    @Property
    private String credentialSubjectHash;

    @Property
    private List<SupportingDocument> supportingDocuments = new ArrayList<>();

    @Property
    private String status;

    @Property
    private ProofData proof;

    // Blockchain metadata
    @Property
    private String createdAt;

    @Property
    private String updatedAt;

    @Property
    private String blockchainTxId;

    @Property
    private Long blockNumber;

    // Revocation fields
    @Property
    private String revokedBy;

    @Property
    private String revocationReason;

    @Property
    private String revokedAt;

    @Property
    private String revocationTxId;

    @Property
    private Long revocationBlockNumber;

    public VerifiableCredential() {
        // Default constructor for serialization
        this.context = new ArrayList<>();
        this.credentialTypes = new ArrayList<>();
    }

    public VerifiableCredential(List<String> context, String credentialId, List<String> type,
                                String issuer, String issuanceDate, String expirationDate, String subjectDID,
                                String credentialSubjectHash, String status, ProofData proof,
                                String createdAt, String updatedAt, String txId, long blockNumber) {
        this.context = context != null ? context : new ArrayList<>();
        this.id = credentialId;
        this.credentialTypes = type != null ? type : new ArrayList<>();
        this.issuer = issuer;
        this.issuanceDate = issuanceDate;
        this.expirationDate = expirationDate;
        this.subjectDID = subjectDID;
        this.credentialSubjectHash = credentialSubjectHash;
        this.status = status;
        this.proof = proof;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.blockchainTxId = txId;
        this.blockNumber = blockNumber;
    }
}
