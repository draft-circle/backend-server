package com.writerbubble.draftcircle.services.users;

import com.writerbubble.draftcircle.dtos.auth.UserRegisterDto;
import com.writerbubble.draftcircle.dtos.user.UserShowDto;
import com.writerbubble.draftcircle.dtos.user.UserUpdateDto;
import com.writerbubble.draftcircle.exceptions.DuplicateResourceException;
import com.writerbubble.draftcircle.exceptions.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * <p>Methods for service management</p>
 */
public interface UserService {
    UserShowDto create(UserRegisterDto dto) throws DuplicateResourceException;
    UserShowDto findById(Long id) throws ResourceNotFoundException;
    UserShowDto findByUsername(String username) throws ResourceNotFoundException;
    UserShowDto findByEmail(String email) throws ResourceNotFoundException;
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    UserShowDto update(Long id, UserUpdateDto dto) throws ResourceNotFoundException;
    void delete(Long id) throws ResourceNotFoundException;
    Page<UserShowDto> findAll(Pageable pageable);
}
