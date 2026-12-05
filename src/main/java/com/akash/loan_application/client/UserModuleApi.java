package com.akash.loan_application.client;

import com.akash.loan_application.dto.UserProfile;

public interface UserModuleApi {

    UserProfile getUserProfile(Long userId);

}
