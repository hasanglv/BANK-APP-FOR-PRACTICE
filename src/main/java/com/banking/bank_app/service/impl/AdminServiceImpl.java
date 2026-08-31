package com.banking.bank_app.service.impl;

import com.banking.bank_app.entity.User;
import com.banking.bank_app.repository.UserRepository;
import com.banking.bank_app.service.AdminService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true,level = AccessLevel.PRIVATE)
public class AdminServiceImpl  implements AdminService {
    UserRepository userRepository;


    @Override
    public List<String> getAllUsernames() {
        return userRepository.findAll()
                .stream()
                .map(User::getUsername)
                .toList();
    }
}
