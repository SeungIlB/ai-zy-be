package com.elice.ai_zy.user.service;

import com.auth0.json.mgmt.users.User;

public interface UserService {
    User findUserByAuth0Id(String auth0Id);
    User findUserByEmail(String email);
}