package com.mose.oauthsystem.oauth2;

import com.mose.oauthsystem.Oauth2UserInfo;

import java.util.Map;

/*
 * GithubOAuth2UserInfo - GitHub-specific user information extractor
* */

public class GithubOAuth2UserInfo extends Oauth2UserInfo {
    public GithubOAuth2UserInfo(Map<String, Object> attributes) {
        super(attributes);
    }

    @Override
    public String getId() {
        return ((Integer) attributes.get("id")).toString();
    }

    @Override
    public String getName() {
        return (String) attributes.get("name");
    }

    @Override
    public String getEmail() {
        return (String) attributes.get("email");
    }

    @Override
    public String getImageURL() {
        return (String) attributes.get("avatar_url");
    }
}
