package com.familymeeting.service;

import com.familymeeting.model.entity.User;
import com.familymeeting.repository.UserRepository;
import com.familymeeting.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 微信小程序登录：通过 OpenID 查找或创建用户，返回 JWT Token
     */
    public String loginByWechat(String openid, String unionid) {
        User user = userRepository.findByOpenid(openid)
                .orElseGet(() -> {
                    User newUser = User.builder()
                            .openid(openid)
                            .unionid(unionid)
                            .build();
                    return userRepository.save(newUser);
                });

        return jwtTokenProvider.generateToken(String.valueOf(user.getId()), "USER");
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
}
