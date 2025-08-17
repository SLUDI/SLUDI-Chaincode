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
public final class DIDDocument {

    @Property
    @Setter
    private String id;

    @Property
    @Setter
    private String didVersion;

    @Property
    @Setter
    private String didCreated;

    @Property
    @Setter
    private String didUpdated;

    @Property
    @Setter
    private List<PublicKey> publicKey;

    @Property
    @Setter
    private List<String> authentication;

    @Property
    @Setter
    private List<Services> services;

    @Property
    @Setter
    private String status;

    @Property
    @Setter
    private ProofData proof;

    @Property
    @Setter
    private String blockchainTxId;

    @Property
    @Setter
    private Long blockNumber;

    public DIDDocument() {
        // Default constructor
    }
}
