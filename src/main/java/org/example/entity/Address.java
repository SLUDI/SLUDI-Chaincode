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
public final class Address {

    @Property
    @Setter
    private String street;

    @Property
    @Setter
    private String city;

    @Property
    @Setter
    private String province;

    @Property
    @Setter
    private String postalCode;

    public Address() {
        // Default constructor for serialization
    }
}
