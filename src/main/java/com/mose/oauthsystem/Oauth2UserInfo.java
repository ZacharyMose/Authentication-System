package com.mose.oauthsystem;

import java.util.Map;

/*
Abstract class for oauth2 user info
Provides a commmon interface for different oauth2 providers
* */
public abstract class Oauth2UserInfo {
    protected Map<String, Object> attributes;

    public Oauth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public abstract String getId();
    public abstract String getName();
    public abstract String getEmail();
    public abstract String getImageURL();

}
