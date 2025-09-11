/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.example.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

@Getter
@Setter
@DataType()
@AllArgsConstructor
public class PublicKeys {

    @Property
    private String id;

    @Property
    private String type;

    @Property
    private String controller;

    @Property
    private String publicKeyBase58;

    public PublicKeys() {
        // Default constructor
    }
}
