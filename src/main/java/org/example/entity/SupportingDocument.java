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
        "name", "ipfsCid", "fileType", "side"
})
public class SupportingDocument {

    @Property
    private String name;

    @Property
    private String ipfsCid;

    @Property
    private String fileType;

    @Property
    private String side;

    public SupportingDocument() {}
}

