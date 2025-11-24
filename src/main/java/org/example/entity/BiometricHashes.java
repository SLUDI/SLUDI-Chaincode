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
        "fingerprintHash", "faceImageHash"
})
public class BiometricHashes {

    @Property
    private String fingerprintHash;

    @Property
    private String faceImageHash;

    public BiometricHashes() {
        // Default constructor for serialization
    }
}
