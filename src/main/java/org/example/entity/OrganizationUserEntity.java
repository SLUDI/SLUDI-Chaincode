package org.example.entity;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

import java.util.List;
import java.util.Objects;

@Getter
@Setter
@AllArgsConstructor
@DataType()
@JsonPropertyOrder({
        "fabricUserId", "employeeId", "username", "email",
        "firstName", "lastName", "orgCode", "organizationName",
        "mspId", "roleCode", "permissions", "department", "designation",
        "status", "reason", "registeredAt", "updatedAt", "revokedAt", "restoredAt"
})
public class OrganizationUserEntity {

    @Property
    private String fabricUserId;

    @Property
    private String employeeId;

    @Property
    private String username;

    @Property
    private String email;

    @Property
    private String firstName;

    @Property
    private String lastName;

    @Property
    private String orgCode;

    @Property
    private String organizationName;

    @Property
    private String mspId;

    @Property
    private String roleCode;

    @Property
    private List<String> permissions;

    @Property
    private String department;

    @Property
    private String designation;

    @Property
    private String status; // ACTIVE, REVOKED, RESTORED, etc.

    @Property
    private String reason; // reason for revoke if applicable

    @Property
    private String registeredAt;

    @Property
    private String updatedAt;

    @Property
    private String revokedAt;

    @Property
    private String restoredAt;

    // Constructors
    public OrganizationUserEntity() {}

    public OrganizationUserEntity(
            String fabricUserId,
            String employeeId,
            String username,
            String email,
            String firstName,
            String lastName,
            String orgCode,
            String organizationName,
            String mspId,
            String roleCode,
            List<String> permissions,
            String department,
            String designation,
            String status,
            String registeredAt
    ) {
        this.fabricUserId = fabricUserId;
        this.employeeId = employeeId;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.orgCode = orgCode;
        this.organizationName = organizationName;
        this.mspId = mspId;
        this.roleCode = roleCode;
        this.permissions = permissions;
        this.department = department;
        this.designation = designation;
        this.status = status;
        this.registeredAt = registeredAt;
    }

    // Utility Methods
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrganizationUserEntity)) return false;
        OrganizationUserEntity that = (OrganizationUserEntity) o;
        return Objects.equals(fabricUserId, that.fabricUserId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fabricUserId);
    }

    @Override
    public String toString() {
        return "OrganizationUserEntity{" +
                "fabricUserId='" + fabricUserId + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", organizationName='" + organizationName + '\'' +
                ", roleCode='" + roleCode + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}

