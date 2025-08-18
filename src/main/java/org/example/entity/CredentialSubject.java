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
@DataType()
@AllArgsConstructor
@JsonPropertyOrder({
        "id", "nic", "fullName", "dateOfBirth", "citizenship",
        "gender", "nationality", "biometricHashes", "address"
})
public class CredentialSubject {

    @Property
    private String id;

    @Property
    private String nic;

    @Property
    private String fullName;

    @Property
    private String dateOfBirth;

    @Property
    private String citizenship;

    @Property
    private String gender;

    @Property
    private String nationality;

    @Property
    private BiometricHashes biometricHashes;

    @Property
    private Address address;

    public CredentialSubject() {
        // Default constructor for serialization
    }
}
