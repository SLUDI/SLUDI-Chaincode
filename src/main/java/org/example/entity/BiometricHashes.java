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
@DataType()
@AllArgsConstructor
public final class BiometricHashes {

    @Property
    @Setter
    private String fingerprintHash;

    @Property
    @Setter
    private String faceImageHash;

    public BiometricHashes() {
        // Default constructor for serialization
    }
}
