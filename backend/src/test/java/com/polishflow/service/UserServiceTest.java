package com.polishflow.service;

import com.polishflow.dto.UserResponse;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.User;
import com.polishflow.exception.ResourceNotFoundException;
import com.polishflow.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void aNewUserHasNoLevelYet() {
        when(userRepository.findById(7L)).thenReturn(Optional.of(new User("eren", "eren@example.com", "hash")));

        assertThat(userService.getProfile(7L).cefrLevel()).isNull();
    }

    @Test
    void updateLevelStoresTheChosenLevel() {
        User user = new User("eren", "eren@example.com", "hash");
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));

        UserResponse response = userService.updateLevel(7L, CefrLevel.B1);

        assertThat(response.cefrLevel()).isEqualTo(CefrLevel.B1);
        assertThat(user.getCefrLevel()).isEqualTo(CefrLevel.B1);
    }

    @Test
    void updateLevelForAMissingUserIsNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateLevel(99L, CefrLevel.A1))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
