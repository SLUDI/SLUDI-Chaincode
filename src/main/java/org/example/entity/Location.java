/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.example.entity;
/*
 * SPDX-License-Identifier: Apache-2.0
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

@Getter
@Setter
@DataType()
@AllArgsConstructor
public class Location {

    @Property
    private double latitude;

    @Property
    private double longitude;

    @Property
    private String accuracy;

    public Location() {
        // Default constructor
    }
}
