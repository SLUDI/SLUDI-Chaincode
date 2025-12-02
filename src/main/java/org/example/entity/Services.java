package org.example.entity;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

/**
 * Services class
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@DataType()
@JsonPropertyOrder({
        "id",
        "type",
        "serviceEndpoint"
})
public class Services {

    @Property
    private String id;

    @Property
    private String type;

    @Property
    private String serviceEndpoint;

    /**
     * Validates service data for required fields
     */
    public boolean isValid() {
        return id != null && !id.isEmpty()
                && type != null && !type.isEmpty()
                && serviceEndpoint != null && !serviceEndpoint.isEmpty();
    }

    @Override
    public String toString() {
        return "Services{" +
                "id='" + id + '\'' +
                ", type='" + type + '\'' +
                ", serviceEndpoint='" + serviceEndpoint + '\'' +
                '}';
    }
}
