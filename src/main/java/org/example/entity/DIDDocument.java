/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.example.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

import java.util.List;

@Getter
@Setter
@DataType()
@AllArgsConstructor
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
    private List<PublicKey> publicKey;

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
    }
}
