package com.mose.oauthsystem.oauth2;

import com.mose.oauthsystem.Oauth2UserInfo;

import java.util.Map;

/*
Oauth2UserInfoFactory - Factory to create appropriate user info factory
* */
public class Oauth2UserInfoFactory {
    public static Oauth2UserInfo getOauth2UserInfo(String registrationId, Map<String, Object> attributes) {
        if(registrationId.equalsIgnoreCase("google")){
            return new GithubOAuth2UserInfo(attributes);
        } else if(registrationId.equalsIgnoreCase("github")){
            return new GithubOAuth2UserInfo(attributes);
        } else {
            throw new IllegalArgumentException("Sorry login with" + registrationId + " is not supported yet");
        }
    }

}
