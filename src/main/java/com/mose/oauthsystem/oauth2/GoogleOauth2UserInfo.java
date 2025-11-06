package com.mose.oauthsystem.oauth2;

import com.mose.oauthsystem.Oauth2UserInfo;

import java.util.Map;

/*
GoogleOauth2UserInfo  - Google specific user information extractor
* */
public class GoogleOauth2UserInfo extends Oauth2UserInfo {
    public GoogleOauth2UserInfo(Map<String, Object> attributes) {
        super(attributes);
    }
    @Override
    public String getId() {
        return (String)attributes.get("sub");
    }

    @Override
    public String getName() {
        return (String)attributes.get("name");
    }

    @Override
    public String getEmail() {
        return (String)attributes.get("email");
    }

    @Override
    public String getImageURL() {
        return (String)attributes.get("picture");
    }
}
