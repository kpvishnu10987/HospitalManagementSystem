package com.hospital.management.pattern.prototype;

import com.hospital.management.model.User;

public class DefaultUserPrototype implements UserPrototype {

    private final User source;

    public DefaultUserPrototype(User source) {
        this.source = source;
    }

    @Override
    public User cloneUser() {
        User clone = new User();
        clone.setUsername(source.getUsername());
        clone.setPassword(source.getPassword());
        clone.setFullName(source.getFullName());
        clone.setRole(source.getRole());
        clone.setLinkedPatientId(source.getLinkedPatientId());
        clone.setLinkedDoctorId(source.getLinkedDoctorId());
        return clone;
    }
}
