package com.hospital.management.pattern.prototype;

import org.springframework.stereotype.Component;

import com.hospital.management.model.User;

@Component
public class UserPrototypeRegistry {

    public User cloneFrom(User sourceUser) {
        return new DefaultUserPrototype(sourceUser).cloneUser();
    }
}
