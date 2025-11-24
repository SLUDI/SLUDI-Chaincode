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

@Getter
@Setter
@AllArgsConstructor
@DataType()
@JsonPropertyOrder({
        "proofType", "created", "creator", "issuerDid", "signatureValue"
})
public class ProofData {

    @Property
    private String proofType;

    @Property
    private String created;

    @Property
    private String creator;

    @Property
    private String issuerDid;

    @Property
    private String signatureValue;

    public ProofData() {
        // Default constructor for serialization
    }
}
