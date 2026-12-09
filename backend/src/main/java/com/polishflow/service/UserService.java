package com.polishflow.service;

import com.polishflow.dto.UserResponse;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.User;
import com.polishflow.exception.ResourceNotFoundException;
import com.polishflow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserResponse getProfile(Long userId) {
        return UserResponse.from(findUser(userId));
    }

    /**
     * Sets the level whose lessons the user receives. Used both for the first
     * choice after registering and for changing it later in the settings.
     * Progress already made is kept: it belongs to the items, not to the level.
     */
    @Transactional
    public UserResponse updateLevel(Long userId, CefrLevel level) {
        User user = findUser(userId);
        user.setCefrLevel(level);
        return UserResponse.from(user);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
