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
        "street", "city", "district", "postalCode", "gramaNiladhariDivision",
        "divisionalSecretariat", "state", "country"
})
public class Address {

    @Property
    private String street;

    @Property
    private String city;

    @Property
    private String district;

    @Property
    private String postalCode;

    @Property
    private String divisionalSecretariat;

    @Property
    private String gramaNiladhariDivision;

    @Property
    private String state;

    @Property
    private String country;

    public Address() {
        // Default constructor for serialization
    }
}
