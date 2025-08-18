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
public class CitizenRegistration {

    @Property
    private String userId;

    @Property
    private String publicKeyBase58;

    @Property
    private String fullName;

    @Property
    private String nic;

    @Property
    private String dateOfBirth;

    @Property
    private String fingerprintHash;

    @Property
    private String faceImageHash;

    public CitizenRegistration() {
        // Default constructor
    }
}
