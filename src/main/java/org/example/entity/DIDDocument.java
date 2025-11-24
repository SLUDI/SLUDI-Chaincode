/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.example.entity;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@DataType()
@JsonPropertyOrder({
        "id", "didVersion", "didCreated", "didUpdated", "publicKeys",
        "authentication", "services", "status", "proof", "blockchainTxId", "blockNumber"
})
public class DIDDocument {

    @Property
    private String id;

    @Property
    private String didVersion;

    @Property
    private String didCreated;

    @Property
    private String didUpdated;

    @Property
    private List<PublicKeys> publicKeys;

    @Property
    private List<String> authentication;

    @Property
    private List<Services> services;

    @Property
    private String status;

    @Property
    private ProofData proof;

    @Property
    private String blockchainTxId;

    @Property
    private Long blockNumber;

    public DIDDocument() {
        // Default constructor
        this.publicKeys = new ArrayList<>();
        this.authentication = new ArrayList<>();
        this.services = new ArrayList<>();
    }

    public DIDDocument(String didId, String initialDIDVersion, String nowTime, String nowTime1,
            List<String> authentication, List<Services> services, String active,
            ProofData proof, String txId, long blockNumber) {
        this.id = didId;
        this.didVersion = initialDIDVersion;
        this.didCreated = nowTime;
        this.didUpdated = nowTime1;
        this.authentication = authentication;
        this.services = services;
        this.status = active;
        this.proof = proof;
        this.blockchainTxId = txId;
        this.blockNumber = blockNumber;
        this.publicKeys = new ArrayList<>(); // Initialize to empty list
    }

    public DIDDocument(String didId, String initialDIDVersion, String didCreated, String didUpdated,
            List<PublicKeys> publicKeys, List<String> authentication, List<Services> services,
            String status, ProofData proof, String txId, long blockNumber) {
        this.id = didId;
        this.didVersion = initialDIDVersion;
        this.didCreated = didCreated;
        this.didUpdated = didUpdated;
        this.publicKeys = publicKeys != null ? publicKeys : new ArrayList<>();
        this.authentication = authentication;
        this.services = services;
        this.status = status;
        this.proof = proof;
        this.blockchainTxId = txId;
        this.blockNumber = blockNumber;
    }
}
