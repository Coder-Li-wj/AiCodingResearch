package com.demo.common;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.entity.SysUser;
import com.demo.mapper.SysUserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(SysUserMapper sysUserMapper, PasswordEncoder passwordEncoder) {
        this.sysUserMapper = sysUserMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Long count = sysUserMapper.selectCount(new LambdaQueryWrapper<>());
        if (count == 0) {
            SysUser user = new SysUser();
            user.setUsername("zhangjianguo");
            user.setPassword(passwordEncoder.encode("123456"));
            user.setName("张建国");
            user.setStoreName("朝阳旗舰店");
            user.setStoreId(1L);
            user.setPhone("138****6789");
            user.setStatus(1);
            sysUserMapper.insert(user);
        }
    }
}
