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

@Getter
@Setter
@AllArgsConstructor
@DataType()
@JsonPropertyOrder({
        "id", "type", "controller", "publicKeyBase58"
})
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
