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
public final class Location {

    @Property
    @Setter
    private double latitude;

    @Property
    @Setter
    private double longitude;

    @Property
    @Setter
    private String accuracy;

    public Location() {
        // Default constructor
    }
}
