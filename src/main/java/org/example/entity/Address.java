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
@DataType()
@AllArgsConstructor
@JsonPropertyOrder({
        "street", "city", "district", "postalCode", "gramaNiladhariDivision",
        "divisionalSecretariat", "state", "country"
})
public final class Address {

    @Property
    @Setter
    private String street;

    @Property
    @Setter
    private String city;

    @Property
    @Setter
    private String district;

    @Property
    @Setter
    private String postalCode;

    @Property
    @Setter
    private String divisionalSecretariat;

    @Property
    @Setter
    private String gramaNiladhariDivision;

    @Property
    @Setter
    private String state;

    @Property
    @Setter
    private String country;

    public Address() {
        // Default constructor for serialization
    }
}
